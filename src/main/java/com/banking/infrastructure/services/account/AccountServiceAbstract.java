package com.banking.infrastructure.services.account;

import com.banking.domain.entity.CuentaEntity;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Contrato de las operaciones de persistencia del modulo account. El
 * repository de application depende de este servicio abstracto.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public abstract class AccountServiceAbstract {

  public abstract CuentaEntity guardar(CuentaEntity cuenta);

  public abstract Optional<CuentaEntity> buscarPorNumero(String numeroCuenta);

  public abstract Page<CuentaEntity> listar(Pageable pageable);

  public abstract Page<CuentaEntity> listarPorCliente(Long clienteId, Pageable pageable);

  public abstract boolean existeNumero(String numeroCuenta);

  /** Saldo disponible: saldo inicial mas la suma de los valores de los movimientos. */
  public abstract BigDecimal saldoDisponible(String numeroCuenta);

  /** Recupera el cliente propietario de una cuenta (vacio si no existe). */
  public abstract java.util.Optional<com.banking.domain.entity.ClienteEntity> buscarClienteOpcional(Long clienteId);
}
