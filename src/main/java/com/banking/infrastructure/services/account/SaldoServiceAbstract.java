package com.banking.infrastructure.services.account;

import com.banking.domain.entity.SaldoEntity;

import java.util.Optional;

/**
 * Contrato de las operaciones de persistencia del saldo de una cuenta. El
 * repository de application depende de este servicio abstracto.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public abstract class SaldoServiceAbstract {

  /** Crea o actualiza la fila de saldo de la cuenta. */
  public abstract SaldoEntity guardar(SaldoEntity saldo);

  /** Recupera el saldo de una cuenta (vacio si no existe). */
  public abstract Optional<SaldoEntity> buscarPorNumeroCuenta(String numeroCuenta);

  /** Indica si existe la fila de saldo de la cuenta. */
  public abstract boolean existePorNumeroCuenta(String numeroCuenta);
}
