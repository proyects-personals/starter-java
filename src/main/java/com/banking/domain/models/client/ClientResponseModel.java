package com.banking.domain.models.client;

/**
 * Response Model de cliente: nunca expone la contrasena.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record ClientResponseModel(
    Long clienteId,
    String nombre,
    String direccion,
    String telefono,
    Boolean estado) {}
