package com.banking.domain.constants;

/**
 * Mensajes de negocio del sistema bancario. El mensaje "Saldo no
 * disponible" es parte del contrato del enunciado y no debe alterarse.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public final class MensajesNegocio {

  public static final String SALDO_NO_DISPONIBLE = "Saldo no disponible";
  public static final String VALOR_MAYOR_A_CERO = "El valor del movimiento debe ser mayor a cero";
  public static final String CUENTA_INACTIVA = "La cuenta esta inactiva: no se puede operar";
  public static final String ELIMINACION_SALDO_NEGATIVO = "La eliminacion dejaria el saldo en negativo";
  public static final String CLIENTE_INEXISTENTE_O_INACTIVO = "El cliente indicado no existe o esta inactivo";
  public static final String NOMBRE_OBLIGATORIO = "El nombre del cliente es obligatorio";
  public static final String CONTRASENA_CORTA = "La contrasena debe tener al menos 4 caracteres";
  public static final String CLIENTE_NO_ENCONTRADO = "Cliente con id %s no encontrado";
  public static final String CUENTA_NO_ENCONTRADA = "Cuenta %s no encontrada";
  public static final String MOVIMIENTO_NO_ENCONTRADO = "Movimiento %s no encontrado";

  private MensajesNegocio() {
    throw new UnsupportedOperationException("Clase de constantes");
  }

  /** Formatea un mensaje con un unico parametro (id, numero, etc.). */
  public static String formato(String plantilla, Object valor) {
    return String.format(plantilla, String.valueOf(valor));
  }
}
