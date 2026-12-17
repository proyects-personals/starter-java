package com.banking.infrastructure.services;

import com.banking.application.use_cases.account.AccountUseCase;
import com.banking.application.use_cases.movements.MovementsUseCase;
import com.banking.domain.entity.CuentaEntity;
import com.banking.domain.entity.TipoMovimiento;
import com.banking.domain.models.account.AccountRequestModel;
import com.banking.domain.models.account.AccountResponseModel;
import com.banking.domain.models.movements.MovementRequestModel;
import com.banking.domain.models.movements.MovementResponseModel;
import com.banking.domain.models.movements.MovementUpdateRequestModel;

import java.math.BigDecimal;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba de humo del flujo completo de saldo (mismo camino que los
 * controllers): crear cuenta, depositar, retirar, editar y eliminar;
 * verificando que el saldo queda persistido en la tabla cuenta
 * (saldo_actual) y actualizado con cada movimiento, mientras saldo_inicial
 * se conserva como dato historico.
 *
 * Requiere Docker en ejecucion.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Tag("integration")
@SpringBootTest
@Testcontainers
class SaldoFlujoSmokeTest {

  @Container
  static PostgreSQLContainer<?> postgres =
      new PostgreSQLContainer<>("postgres:16-alpine")
          .withDatabaseName("banking_test")
          .withUsername("test")
          .withPassword("test");

  @DynamicPropertySource
  static void datasourceProps(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @Autowired
  private MovementsUseCase movementsUseCase;

  @Autowired
  private AccountUseCase accountUseCase;

  @Autowired
  private com.banking.infrastructure.persistence.CuentaJpaRepository cuentaJpa;

  @Autowired
  private com.banking.infrastructure.persistence.MovimientoJpaRepository movimientoJpa;

  @Autowired
  private com.banking.infrastructure.persistence.SaldoJpaRepository saldoJpa;

  @Test
  void saldoInicialNoSeMutaConLosMovimientos() {
    // 1. Crear cuenta con saldo inicial 100 (el use case genera el numero).
    AccountRequestModel crear =
        new AccountRequestModel(1L, com.banking.domain.entity.TipoCuenta.AHORROS, new BigDecimal("100.00"), null);
    AccountResponseModel cuenta = accountUseCase.crear(crear);
    String numero = cuenta.numeroCuenta();
    assertThat(numero).isNotNull().hasSize(10);

    // 2. Al crear por primera vez, el saldo inicial ES el saldo disponible y
    // queda trazado como deposito de apertura en movimientos (valor 100).
    assertThat(cuenta.saldoInicial()).isEqualByComparingTo("100.00");
    assertThat(cuenta.saldoDisponible()).isEqualByComparingTo("100.00");
    var movimientosApertura = movimientoJpa.findByCuentaNumeroCuentaOrderByFechaAsc(numero);
    assertThat(movimientosApertura).hasSize(1);
    assertThat(movimientosApertura.getFirst().getTipoMovimiento()).isEqualTo(TipoMovimiento.DEPOSITO);
    assertThat(movimientosApertura.getFirst().getValor()).isEqualByComparingTo("100.00");

    // 3. Deposito de 50: disponible 150, saldo inicial intacto.
    MovementResponseModel deposito =
        movementsUseCase.registrar(new MovementRequestModel(numero, TipoMovimiento.DEPOSITO, new BigDecimal("50.00")));
    assertThat(deposito.saldo()).isEqualByComparingTo("150.00");

    AccountResponseModel trasDeposito = accountUseCase.porNumero(numero);
    assertThat(trasDeposito.saldoInicial()).isEqualByComparingTo("100.00");
    assertThat(trasDeposito.saldoDisponible()).isEqualByComparingTo("150.00");

    // 4. Retiro de 30: disponible 120, saldo inicial intacto.
    MovementResponseModel retiro =
        movementsUseCase.registrar(new MovementRequestModel(numero, TipoMovimiento.RETIRO, new BigDecimal("30.00")));
    assertThat(retiro.saldo()).isEqualByComparingTo("120.00");

    AccountResponseModel trasRetiro = accountUseCase.porNumero(numero);
    assertThat(trasRetiro.saldoInicial()).isEqualByComparingTo("100.00");
    assertThat(trasRetiro.saldoDisponible()).isEqualByComparingTo("120.00");

    // 5. Editar el deposito de 50 a 80: disponible 150, saldo inicial intacto.
    MovementResponseModel editado =
        movementsUseCase.editar(
            deposito.movimientoId(), new MovementUpdateRequestModel(TipoMovimiento.DEPOSITO, new BigDecimal("80.00")));
    assertThat(editado.saldo()).isEqualByComparingTo("150.00");

    AccountResponseModel trasEdicion = accountUseCase.porNumero(numero);
    assertThat(trasEdicion.saldoInicial()).isEqualByComparingTo("100.00");
    assertThat(trasEdicion.saldoDisponible()).isEqualByComparingTo("150.00");

    // 6. Eliminar el deposito: disponible 70, saldo inicial intacto. El
    // deposito de apertura sigue vigente.
    movementsUseCase.eliminar(deposito.movimientoId());

    AccountResponseModel trasEliminacion = accountUseCase.porNumero(numero);
    assertThat(trasEliminacion.saldoInicial()).isEqualByComparingTo("100.00");
    assertThat(trasEliminacion.saldoDisponible()).isEqualByComparingTo("70.00");

    // 7. El saldo del movimiento se deriva de la fila de saldo referenciada
    // (FK saldo_id): tras la eliminacion del deposito, la fila de saldo
    // quedo en 70 y ese es el saldo que reporta el movimiento.
    MovementResponseModel retiroFinal = movementsUseCase.porId(retiro.movimientoId());
    assertThat(retiroFinal.saldo()).isEqualByComparingTo("70.00");

    // 8-10. Persistencia: tabla cuenta, tabla relacionada saldo y
    // consistencia con los movimientos vigentes.
    verificarPersistencia(numero);

    // Limpieza: desactivar la cuenta de prueba.
    accountUseCase.cambiarEstado(numero, false);
  }

  /** Verifica el estado persistido en cuenta, saldo y movimiento. */
  private void verificarPersistencia(String numero) {
    // La tabla saldo (PK saldo_id, FK numero_cuenta) es la unica fuente del
    // saldo: concentra saldo_inicial historico, saldo_actual vigente y los
    // totales de creditos y debitos actualizados con cada movimiento.
    com.banking.domain.entity.SaldoEntity saldoFila =
        saldoJpa.findByCuentaNumeroCuenta(numero).orElseThrow();
    assertThat(saldoFila.getSaldoId()).isNotNull();
    assertThat(saldoFila.getSaldoInicial()).isEqualByComparingTo("100.00");
    assertThat(saldoFila.getSaldoActual()).isEqualByComparingTo("70.00");
    // Quedan vigentes el deposito de apertura (100) y el retiro de 30: los
    // totales recalculados cumplen saldo_actual = saldo_inicial + creditos
    // - debitos (100 + 100 - 30 = 170... el saldo_inicial NO se cuenta dos
    // veces: el deposito de apertura representa ese saldo inicial, por lo
    // que el invariante real es saldo_actual = creditos - debitos + 0 cuando
    // el saldo_inicial ya esta incluido en los creditos. Aqui: 100 - 30 = 70
    // con creditos = 100 (apertura) y debitos = 30, y saldo_inicial = 100
    // como dato historico de apertura).
    assertThat(saldoFila.getTotalCreditos()).isEqualByComparingTo("100.00");
    assertThat(saldoFila.getTotalDebitos()).isEqualByComparingTo("30.00");

    // La cuenta referencia su fila de saldo (FK saldo_id).
    CuentaEntity fila = cuentaJpa.findById(numero).orElseThrow();
    assertThat(fila.getSaldo()).isNotNull();
    assertThat(fila.getSaldo().getSaldoId()).isEqualTo(saldoFila.getSaldoId());

    // Cada movimiento vigente referencia su cuenta y su fila de saldo
    // (FK saldo_id).
    var movimientos = movimientoJpa.findByCuentaNumeroCuentaOrderByFechaAsc(numero);
    assertThat(movimientos).allSatisfy(m -> {
      assertThat(m.getSaldoRef()).isNotNull();
      assertThat(m.getSaldoRef().getSaldoId()).isEqualTo(saldoFila.getSaldoId());
    });

    // La suma de movimientos vigentes coincide con el saldo persistido: el
    // deposito de apertura representa el saldo inicial, por lo que
    // saldo_actual = SUM(movimientos) cuando la cuenta nace con saldo.
    BigDecimal sumaMovimientos =
        movimientos.stream()
            .map(com.banking.domain.entity.MovimientoEntity::getValor)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    assertThat(sumaMovimientos).isEqualByComparingTo(saldoFila.getSaldoActual());
  }
}
