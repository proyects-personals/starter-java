package com.banking.application.account;

import com.banking.application.repositories.account.AccountRepositoryAbstract;
import com.banking.application.shared.exception.NegocioException;
import com.banking.application.use_cases.account.AccountUseCase;
import com.banking.domain.entity.ClienteEntity;
import com.banking.domain.entity.TipoCuenta;
import com.banking.domain.models.account.AccountRequestModel;
import com.banking.domain.models.account.AccountResponseModel;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de los casos de uso de cuentas.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class AccountUseCaseTest {

  @Mock
  private AccountRepositoryAbstract accountRepository;

  private AccountUseCase accountUseCase;

  @BeforeEach
  void setUp() {
    accountUseCase = new AccountUseCase(accountRepository);
  }

  private AccountRequestModel request() {
    return new AccountRequestModel(1L, TipoCuenta.AHORROS, new BigDecimal("100.00"), null);
  }

  private ClienteEntity clienteActivo() {
    ClienteEntity cliente = new ClienteEntity();
    cliente.setPersonaId(1L);
    cliente.setNombre("JOSE LEMA");
    cliente.setEstado(true);
    return cliente;
  }

  private com.banking.domain.models.client.ClientResponseModel clienteModel() {
    return new com.banking.domain.models.client.ClientResponseModel(
        1L, "JOSE LEMA", "OTAVALO SN Y PRINCIPAL", "098254785", true);
  }

  @Test
  @DisplayName("Crear cuenta correctamente con numero unico de 10 digitos")
  void crearCuentaCorrectamente() {
    when(accountRepository.buscarCliente(1L)).thenReturn(clienteActivo());
    when(accountRepository.existeNumero(anyString())).thenReturn(false);
    when(accountRepository.crear(any(AccountRequestModel.class), eq(1L)))
        .thenAnswer(
            inv -> {
              AccountRequestModel req = inv.getArgument(0);
              return new AccountResponseModel(
                  req.numeroCuenta(), clienteModel(), req.tipoCuenta(), req.saldoInicial(), req.saldoInicial(), true);
            });

    AccountResponseModel response = accountUseCase.crear(request());

    assertThat(response.numeroCuenta()).hasSize(10);
    assertThat(response.cliente().clienteId()).isEqualTo(1L);
    assertThat(response.saldoInicial()).isEqualByComparingTo("100.00");
    assertThat(response.saldoDisponible()).isEqualByComparingTo("100.00");
    assertThat(response.estado()).isTrue();
  }

  @Test
  @DisplayName("Rechazar cuenta de cliente inexistente o inactivo")
  void rechazarClienteInvalido() {
    when(accountRepository.buscarCliente(99L)).thenReturn(null);

    assertThatThrownBy(
            () ->
                accountUseCase.crear(new AccountRequestModel(99L, TipoCuenta.CORRIENTE, BigDecimal.ONE, null)))
        .isInstanceOf(NegocioException.class)
        .hasMessageContaining("inactivo");
  }

  @Test
  @DisplayName("Obtener cuenta por numero con saldo disponible calculado")
  void obtenerPorNumero() {
    when(accountRepository.buscarPorNumero("478758"))
        .thenReturn(
            Optional.of(
                new AccountResponseModel(
                    "478758",
                    clienteModel(),
                    TipoCuenta.AHORROS,
                    new BigDecimal("2000.00"),
                    new BigDecimal("1425.00"),
                    true)));

    AccountResponseModel response = accountUseCase.porNumero("478758");

    assertThat(response.numeroCuenta()).isEqualTo("478758");
    assertThat(response.cliente().nombre()).isEqualTo("JOSE LEMA");
    assertThat(response.saldoDisponible()).isEqualByComparingTo("1425.00");
  }
}
