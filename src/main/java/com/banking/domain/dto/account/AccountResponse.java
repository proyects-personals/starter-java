package com.banking.domain.dto.account;

import com.banking.domain.dto.client.ClientResponse;
import com.banking.domain.entity.TipoCuenta;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * DTO HTTP de respuesta de cuenta bancaria. El cliente va anidado como
 * objeto y el saldo disponible proviene de la tabla saldo (FK saldo_id),
 * actualizada con cada movimiento.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Cuenta bancaria del sistema")
public record AccountResponse(
    @Schema(description = "Numero de cuenta unico (PK)", example = "478758") String numeroCuenta,
    @Schema(description = "Cliente propietario de la cuenta") ClientResponse cliente,
    @Schema(description = "Tipo de cuenta", example = "AHORROS") TipoCuenta tipoCuenta,
    @Schema(description = "Saldo inicial (de la tabla saldo)", example = "2000.00") BigDecimal saldoInicial,
    @Schema(description = "Saldo disponible (de la tabla saldo, actualizado con cada movimiento)",
        example = "1425.00") BigDecimal saldoDisponible,
    @Schema(description = "Estado (true=activa)", example = "true") Boolean estado) {}
