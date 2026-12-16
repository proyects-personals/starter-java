package com.banking.application.movements;

import com.banking.application.repositories.movements.MovementsRepositoryAbstract;
import com.banking.application.shared.exception.SaldoNoDisponibleException;
import com.banking.application.shared.exception.TransaccionInvalidaException;
import com.banking.application.use_cases.movements.MovementsUseCase;
import com.banking.domain.entity.TipoMovimiento;
import com.banking.domain.models.movements.MovementListItemModel;
import com.banking.domain.models.movements.MovementRequestModel;
import com.banking.domain.models.movements.MovementResponseModel;
import com.banking.domain.models.movements.MovementUpdateRequestModel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de movimientos: deposito (credito positivo), retiro
 * (debito negativo), mensaje "Saldo no disponible", valores invalidos,
 * edicion, eliminacion y listado por cliente y fechas (caso de uso 5).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class MovementsUseCaseTest {

  @Mock
  private MovementsRepositoryAbstract movementsRepository;

  private MovementsUseCase movementsUseCase;

  @BeforeEach
  void setUp() {
    movementsUseCase = new MovementsUseCase(movementsRepository);
  }

  private com.banking.domain.models.account.AccountResponseModel cuentaModel(String numero) {
    return new com.banking.domain.models.account.AccountResponseModel(
        numero,
        new com.banking.domain.models.client.ClientResponseModel(
            1L, "Jose Lema", "Otavalo sn y principal", "098254785", true),
        TipoMovimiento.DEPOSITO != null ? com.banking.domain.entity.TipoCuenta.AHORROS : null,
        new BigDecimal("2000.00"),
        new BigDecimal("2050.00"),
        true);
  }

  @Test
  @DisplayName("Deposito correcto: valor positivo y saldo incrementado")
  void depositoCorrecto() {
    when(movementsRepository.registrar(any(MovementRequestModel.class)))
        .thenReturn(new MovementResponseModel(1L, cuentaModel("478758"), LocalDateTime.now(), TipoMovimiento.DEPOSITO,
            new BigDecimal("50.00"), new BigDecimal("2050.00")));

    MovementResponseModel response =
        movementsUseCase.registrar(
            new MovementRequestModel("478758", TipoMovimiento.DEPOSITO, new BigDecimal("50.00")));

    assertThat(response.valor()).isEqualByComparingTo("50.00");
    assertThat(response.saldo()).isEqualByComparingTo("2050.00");
    assertThat(response.cuenta().numeroCuenta()).isEqualTo("478758");
    assertThat(response.cuenta().cliente().nombre()).isEqualTo("Jose Lema");
  }

  @Test
  @DisplayName("Retiro correcto: valor negativo y saldo disminuido")
  void retiroCorrecto() {
    when(movementsRepository.registrar(any(MovementRequestModel.class)))
        .thenAnswer(
            inv -> {
              MovementRequestModel req = inv.getArgument(0);
              return new MovementResponseModel(1L, cuentaModel(req.numeroCuenta()), LocalDateTime.now(),
                  req.tipoMovimiento(), req.valor().negate(), new BigDecimal("60.00"));
            });

    MovementResponseModel response =
        movementsUseCase.registrar(
            new MovementRequestModel("478758", TipoMovimiento.RETIRO, new BigDecimal("40.00")));

    assertThat(response.valor()).isEqualByComparingTo("-40.00");
    assertThat(response.saldo()).isEqualByComparingTo("60.00");
  }

  @Test
  @DisplayName("Rechazar retiro sin saldo con mensaje Saldo no disponible")
  void rechazarRetiroSinSaldo() {
    when(movementsRepository.registrar(any(MovementRequestModel.class)))
        .thenThrow(new SaldoNoDisponibleException());

    assertThatThrownBy(
            () ->
                movementsUseCase.registrar(
                    new MovementRequestModel("478758", TipoMovimiento.RETIRO, new BigDecimal("50.00"))))
        .isInstanceOf(SaldoNoDisponibleException.class)
        .hasMessage("Saldo no disponible");
  }

  @Test
  @DisplayName("Rechazar valores negativos o cero")
  void rechazarValorInvalido() {
    assertThatThrownBy(
            () ->
                movementsUseCase.registrar(
                    new MovementRequestModel("478758", TipoMovimiento.DEPOSITO, new BigDecimal("-1"))))
        .isInstanceOf(TransaccionInvalidaException.class);

    assertThatThrownBy(
            () ->
                movementsUseCase.registrar(
                    new MovementRequestModel("478758", TipoMovimiento.DEPOSITO, BigDecimal.ZERO)))
        .isInstanceOf(TransaccionInvalidaException.class);

    verify(movementsRepository, never()).registrar(any());
  }

  @Test
  @DisplayName("Editar movimiento recalcula el saldo")
  void editarMovimiento() {
    when(movementsRepository.editar(eq(1L), any(MovementUpdateRequestModel.class)))
        .thenReturn(new MovementResponseModel(1L, cuentaModel("478758"), LocalDateTime.now(), TipoMovimiento.DEPOSITO,
            new BigDecimal("80.00"), new BigDecimal("180.00")));

    MovementResponseModel response =
        movementsUseCase.editar(1L, new MovementUpdateRequestModel(TipoMovimiento.DEPOSITO, new BigDecimal("80.00")));

    assertThat(response.valor()).isEqualByComparingTo("80.00");
    assertThat(response.saldo()).isEqualByComparingTo("180.00");
  }

  @Test
  @DisplayName("Eliminar movimiento delega en el repository")
  void eliminarMovimiento() {
    movementsUseCase.eliminar(1L);

    verify(movementsRepository).eliminar(1L);
  }

  @Test
  @DisplayName("Listado por cliente y fechas usa el formato del caso de uso 5")
  void listadoPorClienteYFechas() {
    when(movementsRepository.listarPorCliente(eq(2L), any(), any()))
        .thenReturn(
            List.of(
                new MovementListItemModel(
                    LocalDate.now(), "Marianela Montalvo", "478758", "AHORROS",
                    new BigDecimal("2000.00"), true, new BigDecimal("-575.00"), new BigDecimal("1425.00"))));

    var filas = movementsUseCase.listarPorCliente(2L, null, null);

    assertThat(filas).hasSize(1);
    var fila = filas.getFirst();
    assertThat(fila.cliente()).isEqualTo("Marianela Montalvo");
    assertThat(fila.numeroCuenta()).isEqualTo("478758");
    assertThat(fila.tipo()).isEqualTo("AHORROS");
    assertThat(fila.saldoInicial()).isEqualByComparingTo("2000.00");
    assertThat(fila.estado()).isTrue();
    assertThat(fila.movimiento()).isEqualByComparingTo("-575.00");
    assertThat(fila.saldoDisponible()).isEqualByComparingTo("1425.00");
  }
}
