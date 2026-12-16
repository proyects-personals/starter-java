package com.banking.api.shared.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Formato uniforme de error para toda la API. Nunca expone stack traces ni
 * datos sensibles.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Respuesta de error estandar de la API")
public record ApiErrorResponse(
    @Schema(description = "Momento del error") LocalDateTime timestamp,
    @Schema(description = "Codigo HTTP", example = "409") int status,
    @Schema(description = "Tipo de error", example = "BUSINESS_ERROR") String error,
    @Schema(description = "Mensaje legible", example = "Saldo insuficiente para realizar el retiro")
        String message,
    @Schema(description = "Ruta de la peticion", example = "/api/v1/movimientos") String path,
    @Schema(description = "Detalles de validacion cuando aplica") List<String> details) {}
