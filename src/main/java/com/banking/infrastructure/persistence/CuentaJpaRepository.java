package com.banking.infrastructure.persistence;

import com.banking.domain.entity.CuentaEntity;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio JPA de cuentas (detalle de infraestructura).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public interface CuentaJpaRepository extends JpaRepository<CuentaEntity, String> {

  Optional<CuentaEntity> findByNumeroCuenta(String numeroCuenta);

  @Query("SELECT c FROM CuentaEntity c WHERE c.cliente.personaId = :clienteId")
  Page<CuentaEntity> findByClienteId(@Param("clienteId") Long clienteId, Pageable pageable);

  boolean existsByNumeroCuenta(String numeroCuenta);

  /** Saldo disponible: saldo inicial mas la suma de los valores (con signo) de los movimientos. */
  @Query(
      "SELECT COALESCE(c.saldoInicial, 0) + COALESCE((SELECT SUM(m.valor) FROM MovimientoEntity m "
          + "WHERE m.cuenta.numeroCuenta = c.numeroCuenta), 0) "
          + "FROM CuentaEntity c WHERE c.numeroCuenta = :numeroCuenta")
  BigDecimal calcularSaldoDisponible(@Param("numeroCuenta") String numeroCuenta);
}
