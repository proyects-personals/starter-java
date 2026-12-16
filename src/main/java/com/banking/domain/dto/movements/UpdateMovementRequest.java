package com.banking.domain.dto.movements;

import com.banking.domain.entity.TipoMovimiento;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * DTO HTTP de edicion de movimiento.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Solicitud de edicion de movimiento bancario")
public record UpdateMovementRequest(
    @Schema(description = "Nuevo tipo de movimiento", example = "DEPOSITO", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        TipoMovimiento tipoMovimiento,
    @Schema(description = "Nuevo valor (> 0)", example = "600.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Positive
        BigDecimal valor) {}
