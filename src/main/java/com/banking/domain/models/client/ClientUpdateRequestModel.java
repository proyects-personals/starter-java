package com.banking.domain.models.client;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request Model de actualizacion de cliente. La contrasena no se modifica
 * aqui.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record ClientUpdateRequestModel(
    @NotBlank @Size(max = 120) String nombre,
    @NotBlank @Size(max = 200) String direccion,
    @NotBlank @Size(max = 30) String telefono) {}
