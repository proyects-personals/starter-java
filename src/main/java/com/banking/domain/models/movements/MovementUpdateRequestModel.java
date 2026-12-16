package com.banking.domain.models.movements;

import com.banking.domain.entity.TipoMovimiento;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Request Model de edicion de movimiento.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record MovementUpdateRequestModel(
    @NotNull TipoMovimiento tipoMovimiento,
    @NotNull @Positive BigDecimal valor) {}
