package com.banking.domain.dto.account;

import com.banking.domain.entity.TipoCuenta;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * DTO HTTP de creacion de cuenta.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Solicitud de creacion de cuenta bancaria")
public record CreateAccountRequest(
    @Schema(description = "Id del cliente propietario", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        Long clienteId,
    @Schema(description = "Tipo de cuenta", example = "AHORROS", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        TipoCuenta tipoCuenta,
    @Schema(description = "Saldo inicial (>= 0)", example = "100.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @PositiveOrZero
        BigDecimal saldoInicial) {}
