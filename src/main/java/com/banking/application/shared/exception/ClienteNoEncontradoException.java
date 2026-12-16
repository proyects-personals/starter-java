package com.banking.application.shared.exception;

import com.banking.domain.constants.MensajesNegocio;

/**
 * Cliente no encontrado (HTTP 404).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public class ClienteNoEncontradoException extends RuntimeException {

  public ClienteNoEncontradoException(Long clienteId) {
    super(MensajesNegocio.formato(MensajesNegocio.CLIENTE_NO_ENCONTRADO, clienteId));
  }
}
