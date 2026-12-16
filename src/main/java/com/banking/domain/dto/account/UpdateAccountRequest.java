package com.banking.domain.dto.account;

import com.banking.domain.entity.TipoCuenta;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO HTTP de actualizacion de cuenta.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Solicitud de actualizacion de cuenta")
public record UpdateAccountRequest(
    @Schema(description = "Tipo de cuenta", example = "CORRIENTE") TipoCuenta tipoCuenta,
    @Schema(description = "Estado (true=activa)", example = "true") Boolean estado) {}
