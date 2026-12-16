package com.banking.application.shared.exception;

import com.banking.domain.constants.MensajesNegocio;

/**
 * Movimiento no encontrado (HTTP 404).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public class MovimientoNoEncontradoException extends RuntimeException {

  public MovimientoNoEncontradoException(Long movimientoId) {
    super(MensajesNegocio.formato(MensajesNegocio.MOVIMIENTO_NO_ENCONTRADO, movimientoId));
  }
}
