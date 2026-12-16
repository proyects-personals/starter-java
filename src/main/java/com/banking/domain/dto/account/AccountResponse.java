package com.banking.domain.dto.account;

import com.banking.domain.entity.TipoCuenta;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * DTO HTTP de respuesta de cuenta bancaria. El saldo disponible se calcula
 * con los movimientos registrados.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Cuenta bancaria del sistema")
public record AccountResponse(
    @Schema(description = "Numero de cuenta unico (PK)", example = "478758") String numeroCuenta,
    @Schema(description = "Id del cliente propietario", example = "1") Long clienteId,
    @Schema(description = "Tipo de cuenta", example = "AHORROS") TipoCuenta tipoCuenta,
    @Schema(description = "Saldo inicial", example = "2000.00") BigDecimal saldoInicial,
    @Schema(description = "Saldo disponible (saldo inicial + movimientos)", example = "1425.00")
        BigDecimal saldoDisponible,
    @Schema(description = "Estado (true=activa)", example = "true") Boolean estado) {}
