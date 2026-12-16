package com.banking.application.mappers.movements;

import com.banking.application.mappers.account.AccountMapper;
import com.banking.domain.entity.MovimientoEntity;
import com.banking.domain.models.movements.MovementRequestModel;
import com.banking.domain.models.movements.MovementResponseModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

/**
 * Mapper del modulo movements: transforma Request Models en
 * MovimientoEntity y MovimientoEntity en Response Models. Usa el
 * AccountMapper para anidar la cuenta en las respuestas. Centraliza las
 * conversiones; no contiene logica de negocio ni accede a la base de datos.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Component
public class MovementsMapper {

  private final AccountMapper accountMapper;

  public MovementsMapper(AccountMapper accountMapper) {
    this.accountMapper = accountMapper;
  }

  /** Convierte el Request Model en una entidad nueva (sin cuenta ni id). */
  public MovimientoEntity toEntity(MovementRequestModel request, BigDecimal valorConSigno) {
    MovimientoEntity entity = new MovimientoEntity();
    entity.setFecha(LocalDateTime.now());
    entity.setTipoMovimiento(request.tipoMovimiento());
    entity.setValor(valorConSigno);
    return entity;
  }

  /** Aplica los datos de edicion sobre una entidad existente. */
  public void updateEntity(
      MovimientoEntity entity,
      com.banking.domain.models.movements.MovementUpdateRequestModel request,
      BigDecimal valorConSigno) {
    entity.setTipoMovimiento(request.tipoMovimiento());
    entity.setValor(valorConSigno);
  }

  /** Convierte la entidad persistida en el Response Model (cuenta anidada). */
  public MovementResponseModel toResponseModel(MovimientoEntity entity) {
    var cuenta = entity.getCuenta();
    return new MovementResponseModel(
        entity.getMovimientoId(),
        cuenta != null ? accountMapper.toResponseModel(cuenta) : null,
        entity.getFecha(),
        entity.getTipoMovimiento(),
        entity.getValor(),
        entity.getSaldoRef() != null ? entity.getSaldoRef().getSaldoActual() : null);
  }
}
