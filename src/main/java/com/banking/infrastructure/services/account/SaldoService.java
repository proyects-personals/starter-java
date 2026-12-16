package com.banking.infrastructure.services.account;

import com.banking.domain.entity.SaldoEntity;
import com.banking.infrastructure.persistence.SaldoJpaRepository;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio concreto de persistencia de saldos con Spring Data JPA. Solo
 * ejecuta operaciones tecnicas; sin reglas de negocio.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Service
@Transactional
public class SaldoService extends SaldoServiceAbstract {

  private final SaldoJpaRepository jpa;

  public SaldoService(SaldoJpaRepository jpa) {
    this.jpa = jpa;
  }

  @Override
  public SaldoEntity guardar(SaldoEntity saldo) {
    return jpa.save(saldo);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<SaldoEntity> buscarPorNumeroCuenta(String numeroCuenta) {
    return jpa.findByCuentaNumeroCuenta(numeroCuenta);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existePorNumeroCuenta(String numeroCuenta) {
    return jpa.findByCuentaNumeroCuenta(numeroCuenta).isPresent();
  }
}
