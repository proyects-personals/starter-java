package com.banking.domain.dto.movements;

import com.banking.domain.entity.TipoMovimiento;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * DTO HTTP de registro de movimiento. El valor siempre es positivo; el
 * signo lo define el tipo: credito (deposito) positivo, debito (retiro)
 * negativo al almacenarse.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Solicitud de registro de movimiento bancario")
public record CreateMovementRequest(
    @Schema(description = "Numero de cuenta", example = "478758", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        String numeroCuenta,
    @Schema(
        description = "Tipo de movimiento: DEPOSITO (credito) o RETIRO (debito)",
        example = "DEPOSITO",
        requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        TipoMovimiento tipoMovimiento,
    @Schema(description = "Valor del movimiento (> 0)", example = "600.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Positive
        BigDecimal valor) {}
