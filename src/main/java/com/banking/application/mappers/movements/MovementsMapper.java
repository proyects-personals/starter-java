package com.banking.application.mappers.movements;

import com.banking.domain.entity.MovimientoEntity;
import com.banking.domain.models.movements.MovementRequestModel;
import com.banking.domain.models.movements.MovementResponseModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

/**
 * Mapper del modulo movements: transforma Request Models en
 * MovimientoEntity y MovimientoEntity en Response Models. Centraliza las
 * conversiones; no contiene logica de negocio ni accede a la base de datos.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Component
public class MovementsMapper {

  /** Convierte el Request Model en una entidad nueva (sin cuenta ni id). */
  public MovimientoEntity toEntity(MovementRequestModel request, BigDecimal valorConSigno, BigDecimal saldoResultante) {
    MovimientoEntity entity = new MovimientoEntity();
    entity.setFecha(LocalDateTime.now());
    entity.setTipoMovimiento(request.tipoMovimiento());
    entity.setValor(valorConSigno);
    entity.setSaldo(saldoResultante);
    return entity;
  }

  /** Aplica los datos de edicion sobre una entidad existente. */
  public void updateEntity(
      MovimientoEntity entity,
      com.banking.domain.models.movements.MovementUpdateRequestModel request,
      BigDecimal valorConSigno,
      BigDecimal saldoResultante) {
    entity.setTipoMovimiento(request.tipoMovimiento());
    entity.setValor(valorConSigno);
    entity.setSaldo(saldoResultante);
  }

  /** Convierte la entidad persistida en el Response Model. */
  public MovementResponseModel toResponseModel(MovimientoEntity entity) {
    return new MovementResponseModel(
        entity.getMovimientoId(),
        entity.getCuenta() != null ? entity.getCuenta().getNumeroCuenta() : null,
        entity.getFecha(),
        entity.getTipoMovimiento(),
        entity.getValor(),
        entity.getSaldo());
  }
}
