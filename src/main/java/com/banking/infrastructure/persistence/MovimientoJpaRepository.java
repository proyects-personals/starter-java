package com.banking.infrastructure.persistence;

import com.banking.domain.entity.MovimientoEntity;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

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
}
