package com.banking.domain.constants;

/**
 * Reglas de negocio del sistema bancario centralizadas como constantes.
 * Cualquier cambio de una regla se hace aqui y se propaga a toda la app.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public final class ReglasNegocio {

  /** Longitud minima de la contrasena de un cliente (enunciado: 4). */
  public static final int CONTRASENA_MIN = 4;

  /** Longitud maxima de la contrasena de un cliente (limite BCrypt). */
  public static final int CONTRASENA_MAX = 72;

  /** Longitud maxima del nombre de una persona. */
  public static final int NOMBRE_MAX = 120;

  /** Longitud maxima de la direccion de una persona. */
  public static final int DIRECCION_MAX = 200;

  /** Longitud maxima del telefono de una persona. */
  public static final int TELEFONO_MAX = 30;

  /** Longitud maxima de la identificacion generada. */
  public static final int IDENTIFICACION_MAX = 40;

  /** Digitos del numero de cuenta generado automaticamente. */
  public static final int NUMERO_CUENTA_DIGITOS = 10;

  /** Valor maximo del numero de cuenta generado (10 digitos). */
  public static final long NUMERO_CUENTA_MAX = 10_000_000_000L;

  /** Escala decimal del dinero (2 decimales). */
  public static final int DINERO_ESCALA = 2;

  /** Meses por defecto del periodo del estado de cuenta. */
  public static final int REPORTE_MESES_DEFECTO = 1;

  /** Tamano de pagina por defecto de los listados paginados. */
  public static final int PAGINA_TAMANO_DEFECTO = 10;

  private ReglasNegocio() {
    throw new UnsupportedOperationException("Clase de constantes");
  }
}
