package com.banking.domain.dto.client;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

/**
 * DTO HTTP de cambio de estado de cliente.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Solicitud de cambio de estado del cliente")
public record ChangeStatusRequest(
    @Schema(description = "Nuevo estado (true=activo)", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        Boolean estado) {}
