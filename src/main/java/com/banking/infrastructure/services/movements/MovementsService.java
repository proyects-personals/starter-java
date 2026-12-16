package com.banking.infrastructure.services.movements;

import com.banking.domain.entity.MovimientoEntity;
import com.banking.domain.entity.TipoMovimiento;
import com.banking.infrastructure.persistence.MovimientoJpaRepository;

import jakarta.persistence.criteria.Predicate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio concreto de persistencia de movimientos con JPA Specifications
 * para filtros dinamicos de reportes. Solo ejecuta operaciones tecnicas;
 * sin reglas de negocio.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Service
@Transactional
public class MovementsService extends MovementsServiceAbstract {

  private final MovimientoJpaRepository jpa;

  public MovementsService(MovimientoJpaRepository jpa) {
    this.jpa = jpa;
  }

  @Override
  public MovimientoEntity guardar(MovimientoEntity movimiento) {
    // Load-or-new: con id existente actualiza la entidad gestionada.
    MovimientoEntity entity =
        movimiento.getMovimientoId() == null
            ? new MovimientoEntity()
            : jpa.findById(movimiento.getMovimientoId()).orElseThrow();
    if (entity.getCuenta() == null) {
      entity.setCuenta(movimiento.getCuenta());
    }
    if (entity.getSaldoRef() == null) {
      entity.setSaldoRef(movimiento.getSaldoRef());
    }
    entity.setFecha(movimiento.getFecha());
    entity.setTipoMovimiento(movimiento.getTipoMovimiento());
    entity.setValor(movimiento.getValor());
    entity.setSaldo(movimiento.getSaldo());
    return jpa.save(entity);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<MovimientoEntity> buscarPorId(Long movimientoId) {
    return jpa.findById(movimientoId);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<MovimientoEntity> listar(Pageable pageable) {
    return jpa.findAll(pageable);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<MovimientoEntity> listarPorCuenta(String numeroCuenta, Pageable pageable) {
    return jpa.findByCuentaNumeroCuenta(numeroCuenta, pageable);
  }

  @Override
  @Transactional(readOnly = true)
  public List<MovimientoEntity> listarTodosPorCuenta(String numeroCuenta) {
    return jpa.findByCuentaNumeroCuentaOrderByFechaAsc(numeroCuenta);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<MovimientoEntity> buscarConFiltros(
      LocalDateTime fechaInicio,
      LocalDateTime fechaFin,
      String numeroCuenta,
      TipoMovimiento tipoMovimiento,
      Pageable pageable) {
    Specification<MovimientoEntity> spec = (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      if (fechaInicio != null) {
        predicates.add(cb.greaterThanOrEqualTo(root.get("fecha"), fechaInicio));
      }
      if (fechaFin != null) {
        predicates.add(cb.lessThanOrEqualTo(root.get("fecha"), fechaFin));
      }
      if (numeroCuenta != null && !numeroCuenta.isBlank()) {
        predicates.add(cb.equal(root.get("cuenta").get("numeroCuenta"), numeroCuenta));
      }
      if (tipoMovimiento != null) {
        predicates.add(cb.equal(root.get("tipoMovimiento"), tipoMovimiento));
      }
      return cb.and(predicates.toArray(Predicate[]::new));
    };
    return jpa.findAll(spec, pageable);
  }

  @Override
  public void eliminar(Long movimientoId) {
    jpa.deleteById(movimientoId);
  }

  @Override
  @Transactional(readOnly = true)
  public BigDecimal totalCreditos(String numeroCuenta) {
    BigDecimal total = jpa.sumarCreditos(numeroCuenta);
    return total != null ? total : BigDecimal.ZERO;
  }

  @Override
  @Transactional(readOnly = true)
  public BigDecimal totalDebitos(String numeroCuenta) {
    BigDecimal total = jpa.sumarDebitos(numeroCuenta);
    return total != null ? total : BigDecimal.ZERO;
  }
}
