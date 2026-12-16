package com.banking.domain.dto.client;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO HTTP de creacion de cliente. Solo pide los datos del enunciado:
 * nombre, direccion, telefono, contrasena y estado. Se transforma en
 * ClientRequestModel antes de ejecutar el caso de uso.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Solicitud de creacion de cliente")
public record CreateClientRequest(
    @Schema(
        description = "Nombre completo",
        example = "Jose Lema",
        requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 120)
        String nombre,
    @Schema(
        description = "Direccion domiciliaria",
        example = "Otavalo sn y principal",
        requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 200)
        String direccion,
    @Schema(
        description = "Telefono de contacto",
        example = "098254785",
        requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 30)
        String telefono,
    @Schema(
        description = "Contrasena (min 4 caracteres)",
        example = "1234",
        requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(min = 4, max = 72)
        String contrasena,
    @Schema(description = "Estado del cliente (true=activo)", example = "true")
        Boolean estado) {}
