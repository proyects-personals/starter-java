package com.banking.application.use_cases.account;

import com.banking.application.repositories.account.AccountRepositoryAbstract;
import com.banking.application.shared.exception.CuentaNoEncontradaException;
import com.banking.application.shared.exception.NegocioException;
import com.banking.domain.constants.MensajesNegocio;
import com.banking.domain.constants.ReglasNegocio;
import com.banking.domain.models.account.AccountRequestModel;
import com.banking.domain.models.account.AccountResponseModel;
import com.banking.domain.models.account.AccountUpdateRequestModel;

import java.security.SecureRandom;
import java.util.Random;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Casos de uso del modulo account: crear, consultar, actualizar y cambiar
 * estado. Valida los datos de entrada y de salida, coordina la operacion e
 * invoca al repository del modulo.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Service
public class AccountUseCase {

  private static final Random RANDOM = new SecureRandom();

  private final AccountRepositoryAbstract accountRepository;

  public AccountUseCase(AccountRepositoryAbstract accountRepository) {
    this.accountRepository = accountRepository;
  }

  @Transactional
  public AccountResponseModel crear(AccountRequestModel request) {
    validarEntrada(request);

    // Regla de negocio: el cliente debe existir y estar activo.
    var cliente = accountRepository.buscarCliente(request.clienteId());
    if (cliente == null || !Boolean.TRUE.equals(cliente.getEstado())) {
      throw new NegocioException(MensajesNegocio.CLIENTE_INEXISTENTE_O_INACTIVO);
    }

    // Regla de negocio: numero de cuenta unico de 10 digitos.
    String numero = generarNumeroUnico();
    AccountRequestModel conNumero =
        new AccountRequestModel(request.clienteId(), request.tipoCuenta(), request.saldoInicial(), numero);

    AccountResponseModel response = accountRepository.crear(conNumero, request.clienteId());
    validarSalida(response);
    return response;
  }

  @Transactional(readOnly = true)
  public AccountResponseModel porNumero(String numeroCuenta) {
    return accountRepository
        .buscarPorNumero(numeroCuenta)
        .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
  }

  @Transactional(readOnly = true)
  public Page<AccountResponseModel> listar(Pageable pageable) {
    return accountRepository.listar(pageable);
  }

  @Transactional(readOnly = true)
  public Page<AccountResponseModel> porCliente(Long clienteId, Pageable pageable) {
    return accountRepository.listarPorCliente(clienteId, pageable);
  }

  @Transactional
  public AccountResponseModel actualizar(String numeroCuenta, AccountUpdateRequestModel request) {
    AccountResponseModel response = accountRepository.actualizar(numeroCuenta, request);
    validarSalida(response);
    return response;
  }

  @Transactional
  public AccountResponseModel cambiarEstado(String numeroCuenta, boolean estado) {
    AccountResponseModel response = accountRepository.cambiarEstado(numeroCuenta, estado);
    validarSalida(response);
    return response;
  }

  private void validarEntrada(AccountRequestModel request) {
    if (request.clienteId() == null) {
      throw new IllegalArgumentException("El cliente de la cuenta es obligatorio");
    }
    if (request.tipoCuenta() == null) {
      throw new IllegalArgumentException("El tipo de cuenta es obligatorio");
    }
    if (request.saldoInicial() == null || request.saldoInicial().signum() < 0) {
      throw new IllegalArgumentException("El saldo inicial no puede ser negativo");
    }
  }

  private void validarSalida(AccountResponseModel response) {
    if (response == null || response.numeroCuenta() == null) {
      throw new IllegalStateException("La operacion no devolvio una cuenta valida");
    }
  }

  private String generarNumeroUnico() {
    String numero;
    do {
      numero =
          String.format(
              "%0" + ReglasNegocio.NUMERO_CUENTA_DIGITOS + "d", RANDOM.nextLong(ReglasNegocio.NUMERO_CUENTA_MAX));
    } while (accountRepository.existeNumero(numero));
    return numero;
  }
}
