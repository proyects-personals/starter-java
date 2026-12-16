package com.banking.infrastructure.persistence;

import com.banking.domain.entity.MovimientoEntity;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio JPA de movimientos (detalle de infraestructura).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public interface MovimientoJpaRepository
    extends JpaRepository<MovimientoEntity, Long>, JpaSpecificationExecutor<MovimientoEntity> {

  Page<MovimientoEntity> findByCuentaNumeroCuenta(String numeroCuenta, Pageable pageable);

  List<MovimientoEntity> findByCuentaNumeroCuentaOrderByFechaAsc(String numeroCuenta);

  /** Suma de los valores positivos (depositos) vigentes de una cuenta. */
  @Query("SELECT SUM(m.valor) FROM MovimientoEntity m WHERE m.cuenta.numeroCuenta = :numeroCuenta AND m.valor > 0")
  BigDecimal sumarCreditos(@Param("numeroCuenta") String numeroCuenta);

  /** Suma de los valores absolutos de los retiros vigentes de una cuenta. */
  @Query("SELECT SUM(ABS(m.valor)) FROM MovimientoEntity m WHERE m.cuenta.numeroCuenta = :numeroCuenta AND m.valor < 0")
  BigDecimal sumarDebitos(@Param("numeroCuenta") String numeroCuenta);
}
