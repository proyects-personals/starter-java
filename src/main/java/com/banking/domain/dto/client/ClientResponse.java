package com.banking.domain.dto.client;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO HTTP de respuesta de cliente: nunca incluye la contrasena. Genero,
 * edad e identificacion se generan por detras y no se exponen.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Cliente del sistema bancario")
public record ClientResponse(
    @Schema(description = "Identificador del cliente", example = "1") Long clienteId,
    @Schema(description = "Nombre completo", example = "Jose Lema") String nombre,
    @Schema(description = "Direccion", example = "Otavalo sn y principal") String direccion,
    @Schema(description = "Telefono", example = "098254785") String telefono,
    @Schema(description = "Estado (true=activo)", example = "true") Boolean estado) {

  /**
   * Ejemplo estatico para la documentacion de Swagger: se usa en las
   * respuestas que anidan el cliente como objeto.
   */
  @Schema(description = "Ejemplo de cliente anidado")
  public static final ClientResponse EJEMPLO =
      new ClientResponse(1L, "Jose Lema", "Otavalo sn y principal", "098254785", true);
}
