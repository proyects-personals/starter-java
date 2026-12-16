package com.banking.infrastructure.persistence;

import com.banking.domain.entity.SaldoEntity;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA de saldos (detalle de infraestructura). PK propia
 * saldo_id; FK numero_cuenta hacia cuenta (relacion 1:1).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public interface SaldoJpaRepository extends JpaRepository<SaldoEntity, Long> {

  Optional<SaldoEntity> findByCuentaNumeroCuenta(String numeroCuenta);
}
