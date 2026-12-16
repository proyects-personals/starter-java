package com.banking.application.repositories.account;

import com.banking.application.mappers.account.AccountMapper;
import com.banking.application.shared.exception.CuentaNoEncontradaException;
import com.banking.domain.entity.ClienteEntity;
import com.banking.domain.entity.CuentaEntity;
import com.banking.domain.models.account.AccountRequestModel;
import com.banking.domain.models.account.AccountResponseModel;
import com.banking.domain.models.account.AccountUpdateRequestModel;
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

  public AccountRepository(AccountServiceAbstract accountService, AccountMapper accountMapper) {
    this.accountService = accountService;
    this.accountMapper = accountMapper;
  }

  @Override
  public AccountResponseModel crear(AccountRequestModel request, Long clienteId) {
    CuentaEntity entity = accountMapper.toEntity(request);
    entity.setCliente(
        accountService
            .buscarClienteOpcional(clienteId)
            .orElseThrow(() -> new IllegalArgumentException("Cliente " + clienteId + " no existe")));
    CuentaEntity guardada = accountService.guardar(entity);
    return accountMapper.toResponseModel(guardada, guardada.getSaldoInicial());
  }

  @Override
  public AccountResponseModel actualizar(String numeroCuenta, AccountUpdateRequestModel request) {
    CuentaEntity actual =
        accountService
            .buscarPorNumero(numeroCuenta)
            .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
    accountMapper.updateEntity(actual, request);
    CuentaEntity guardada = accountService.guardar(actual);
    return accountMapper.toResponseModel(guardada, accountService.saldoDisponible(numeroCuenta));
  }

  @Override
  public AccountResponseModel cambiarEstado(String numeroCuenta, boolean estado) {
    CuentaEntity actual =
        accountService
            .buscarPorNumero(numeroCuenta)
            .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
    actual.setEstado(estado);
    CuentaEntity guardada = accountService.guardar(actual);
    return accountMapper.toResponseModel(guardada, accountService.saldoDisponible(numeroCuenta));
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<AccountResponseModel> buscarPorNumero(String numeroCuenta) {
    return accountService
        .buscarPorNumero(numeroCuenta)
        .map(c -> accountMapper.toResponseModel(c, accountService.saldoDisponible(numeroCuenta)));
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AccountResponseModel> listar(Pageable pageable) {
    return accountService
        .listar(pageable)
        .map(c -> accountMapper.toResponseModel(c, accountService.saldoDisponible(c.getNumeroCuenta())));
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AccountResponseModel> listarPorCliente(Long clienteId, Pageable pageable) {
    return accountService
        .listarPorCliente(clienteId, pageable)
        .map(c -> accountMapper.toResponseModel(c, accountService.saldoDisponible(c.getNumeroCuenta())));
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
