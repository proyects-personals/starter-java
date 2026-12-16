package com.banking.application.shared.exception;

/**
 * Excepcion base de negocio de la capa application: saldo no disponible,
 * cuenta/cliente inactivo, valores invalidos.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public class NegocioException extends RuntimeException {

  public NegocioException(String message) {
    super(message);
  }
}
