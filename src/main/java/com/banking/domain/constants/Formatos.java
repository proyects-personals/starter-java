package com.banking.domain.constants;

import java.time.format.DateTimeFormatter;

/**
 * Formatos de fecha y hora usados en reportes y respuestas.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public final class Formatos {

  /** Formato de fecha y hora de los reportes PDF. */
  public static final DateTimeFormatter FECHA_HORA_REPORTE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private Formatos() {
    throw new UnsupportedOperationException("Clase de constantes");
  }
}
