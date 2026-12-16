package com.banking.application.shared.exception;

import com.banking.domain.constants.MensajesNegocio;

/**
 * Saldo insuficiente para un retiro (HTTP 409). El mensaje exacto
 * "Saldo no disponible" es parte del contrato del enunciado.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public class SaldoNoDisponibleException extends NegocioException {

  public SaldoNoDisponibleException() {
    super(MensajesNegocio.SALDO_NO_DISPONIBLE);
  }
}
