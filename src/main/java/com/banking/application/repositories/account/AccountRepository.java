package com.banking.application.repositories.account;

import com.banking.application.mappers.account.AccountMapper;
import com.banking.application.repositories.movements.MovementsRepositoryAbstract;
import com.banking.application.shared.exception.CuentaNoEncontradaException;
import com.banking.domain.entity.ClienteEntity;
import com.banking.domain.entity.CuentaEntity;
import com.banking.domain.entity.TipoMovimiento;
import com.banking.domain.models.account.AccountRequestModel;
import com.banking.domain.models.account.AccountResponseModel;
import com.banking.domain.models.account.AccountUpdateRequestModel;
import com.banking.domain.models.movements.MovementRequestModel;
import com.banking.infrastructure.services.account.AccountServiceAbstract;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository del modulo account: contiene la logica de negocio de las
 * operaciones del modulo, usa el AccountMapper para las conversiones y
 * delega la persistencia al AccountServiceAbstract de infrastructure.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Component
@Transactional
public class AccountRepository extends AccountRepositoryAbstract {

  private final AccountServiceAbstract accountService;
  private final AccountMapper accountMapper;
  private final MovementsRepositoryAbstract movementsRepository;

  public AccountRepository(
      AccountServiceAbstract accountService,
      AccountMapper accountMapper,
      MovementsRepositoryAbstract movementsRepository) {
    this.accountService = accountService;
    this.accountMapper = accountMapper;
    this.movementsRepository = movementsRepository;
  }

  @Override
  public AccountResponseModel crear(AccountRequestModel request, Long clienteId) {
    CuentaEntity entity = accountMapper.toEntity(request);
    entity.setCliente(
        accountService
            .buscarClienteOpcional(clienteId)
            .orElseThrow(() -> new IllegalArgumentException("Cliente " + clienteId + " no existe")));
    CuentaEntity guardada = accountService.guardar(entity);

    // El saldo inicial mayor a cero se registra como deposito de apertura:
    // queda trazado en movimientos y actualiza la fila de saldo.
    if (request.saldoInicial() != null && request.saldoInicial().signum() > 0) {
      movementsRepository.registrar(
          new MovementRequestModel(
              guardada.getNumeroCuenta(), TipoMovimiento.DEPOSITO, request.saldoInicial()));
    }

    return accountMapper.toResponseModel(accountService.buscarPorNumero(guardada.getNumeroCuenta()).orElseThrow());
  }
  @Override
  public AccountResponseModel actualizar(String numeroCuenta, AccountUpdateRequestModel request) {
    CuentaEntity actual =
        accountService
            .buscarPorNumero(numeroCuenta)
            .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
    accountMapper.updateEntity(actual, request);
    CuentaEntity guardada = accountService.guardar(actual);
    return accountMapper.toResponseModel(guardada);
  }

  @Override
  public AccountResponseModel cambiarEstado(String numeroCuenta, boolean estado) {
    CuentaEntity actual =
        accountService
            .buscarPorNumero(numeroCuenta)
            .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
    actual.setEstado(estado);
    CuentaEntity guardada = accountService.guardar(actual);
    return accountMapper.toResponseModel(guardada);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<AccountResponseModel> buscarPorNumero(String numeroCuenta) {
    return accountService.buscarPorNumero(numeroCuenta).map(accountMapper::toResponseModel);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AccountResponseModel> listar(Pageable pageable) {
    return accountService.listar(pageable).map(accountMapper::toResponseModel);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AccountResponseModel> listarPorCliente(Long clienteId, Pageable pageable) {
    return accountService.listarPorCliente(clienteId, pageable).map(accountMapper::toResponseModel);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existeNumero(String numeroCuenta) {
    return accountService.existeNumero(numeroCuenta);
  }

  @Override
  @Transactional(readOnly = true)
  public BigDecimal saldoDisponible(String numeroCuenta) {
    return accountService.saldoDisponible(numeroCuenta);
  }

  @Override
  @Transactional(readOnly = true)
  public ClienteEntity buscarCliente(Long clienteId) {
    return accountService.buscarClienteOpcional(clienteId).orElse(null);
  }
}
