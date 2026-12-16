package com.banking.domain.models.client;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request Model de creacion de cliente. Solo transporta los datos del
 * enunciado: nombre, direccion, telefono, contrasena y estado. Genero, edad
 * e identificacion se generan por detras en el caso de uso.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record ClientRequestModel(
    @NotBlank @Size(max = 120) String nombre,
    @NotBlank @Size(max = 200) String direccion,
    @NotBlank @Size(max = 30) String telefono,
    @NotBlank @Size(min = 4, max = 72) String contrasena,
    Boolean estado) {}
