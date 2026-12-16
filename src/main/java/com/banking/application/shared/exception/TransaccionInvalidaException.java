package com.banking.application.shared.exception;

import com.banking.domain.constants.MensajesNegocio;

/**
 * Transaccion invalida: valores no positivos o cuenta inactiva (HTTP 400).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public class TransaccionInvalidaException extends NegocioException {

  public TransaccionInvalidaException(String message) {
    super(message);
  }

  public static TransaccionInvalidaException valorInvalido() {
    return new TransaccionInvalidaException(MensajesNegocio.VALOR_MAYOR_A_CERO);
  }

  public static TransaccionInvalidaException cuentaInactiva() {
    return new TransaccionInvalidaException(MensajesNegocio.CUENTA_INACTIVA);
  }

  public static TransaccionInvalidaException eliminacionSaldoNegativo() {
    return new TransaccionInvalidaException(MensajesNegocio.ELIMINACION_SALDO_NEGATIVO);
  }
}
