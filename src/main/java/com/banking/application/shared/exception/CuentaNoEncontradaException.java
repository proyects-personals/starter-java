package com.banking.application.shared.exception;

import com.banking.domain.constants.MensajesNegocio;

/**
 * Cuenta no encontrada (HTTP 404).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public class CuentaNoEncontradaException extends RuntimeException {

  public CuentaNoEncontradaException(String numeroCuenta) {
    super(MensajesNegocio.formato(MensajesNegocio.CUENTA_NO_ENCONTRADA, numeroCuenta));
  }
}
