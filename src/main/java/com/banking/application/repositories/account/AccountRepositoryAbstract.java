package com.banking.application.repositories.account;

import com.banking.domain.models.account.AccountRequestModel;
import com.banking.domain.models.account.AccountResponseModel;
import com.banking.domain.models.account.AccountUpdateRequestModel;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Contrato del repository del modulo account. El use case depende de esta
 * clase abstracta y no de su implementacion concreta.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public abstract class AccountRepositoryAbstract {

  /** Crea una cuenta con el numero indicado y devuelve el Response Model. */
  public abstract AccountResponseModel crear(AccountRequestModel request, Long clienteId);

  /** Actualiza tipo y/o estado de la cuenta. */
  public abstract AccountResponseModel actualizar(String numeroCuenta, AccountUpdateRequestModel request);

  /** Cambia el estado (activar/desactivar) de una cuenta. */
  public abstract AccountResponseModel cambiarEstado(String numeroCuenta, boolean estado);

  public abstract Optional<AccountResponseModel> buscarPorNumero(String numeroCuenta);

  public abstract Page<AccountResponseModel> listar(Pageable pageable);

  public abstract Page<AccountResponseModel> listarPorCliente(Long clienteId, Pageable pageable);

  public abstract boolean existeNumero(String numeroCuenta);

  /** Saldo disponible: saldo inicial mas la suma de los valores de los movimientos. */
  public abstract BigDecimal saldoDisponible(String numeroCuenta);

  /** Recupera el cliente propietario (null si no existe); valida existencia al crear. */
  public abstract com.banking.domain.entity.ClienteEntity buscarCliente(Long clienteId);
}
