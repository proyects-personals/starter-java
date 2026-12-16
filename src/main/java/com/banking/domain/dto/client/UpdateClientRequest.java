package com.banking.domain.dto.client;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO HTTP de actualizacion de cliente.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Solicitud de actualizacion de cliente")
public record UpdateClientRequest(
    @Schema(description = "Nombre completo", example = "Jose Lema")
        @NotBlank
        @Size(max = 120)
        String nombre,
    @Schema(description = "Direccion domiciliaria", example = "Otavalo sn y principal")
        @NotBlank
        @Size(max = 200)
        String direccion,
    @Schema(description = "Telefono de contacto", example = "098254785")
        @NotBlank
        @Size(max = 30)
        String telefono) {}
