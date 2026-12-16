package com.banking.infrastructure.services.movements;

import com.banking.domain.entity.MovimientoEntity;
import com.banking.domain.entity.TipoMovimiento;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Contrato de las operaciones de persistencia del modulo movements. El
 * repository de application depende de este servicio abstracto.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public abstract class MovementsServiceAbstract {

  public abstract MovimientoEntity guardar(MovimientoEntity movimiento);

  public abstract Optional<MovimientoEntity> buscarPorId(Long movimientoId);

  public abstract Page<MovimientoEntity> listar(Pageable pageable);

  public abstract Page<MovimientoEntity> listarPorCuenta(String numeroCuenta, Pageable pageable);

  /** Todos los movimientos de una cuenta ordenados por fecha (sin paginar). */
  public abstract List<MovimientoEntity> listarTodosPorCuenta(String numeroCuenta);

  public abstract Page<MovimientoEntity> buscarConFiltros(
      LocalDateTime fechaInicio,
      LocalDateTime fechaFin,
      String numeroCuenta,
      TipoMovimiento tipoMovimiento,
      Pageable pageable);

  public abstract void eliminar(Long movimientoId);

  /** Suma de los valores positivos (depositos) vigentes de una cuenta. */
  public abstract BigDecimal totalCreditos(String numeroCuenta);

  /** Suma de los valores absolutos de los retiros vigentes de una cuenta. */
  public abstract BigDecimal totalDebitos(String numeroCuenta);
}
