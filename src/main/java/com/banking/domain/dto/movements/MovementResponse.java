package com.banking.domain.dto.movements;

import com.banking.domain.entity.TipoMovimiento;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO HTTP de respuesta de movimiento. El valor lleva signo: credito
 * (deposito) positivo, debito (retiro) negativo. El saldo es el disponible
 * resultante de la transaccion.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Movimiento bancario registrado")
public record MovementResponse(
    @Schema(description = "Id del movimiento", example = "1") Long movimientoId,
    @Schema(description = "Numero de cuenta", example = "478758") String numeroCuenta,
    @Schema(description = "Fecha y hora de la operacion") LocalDateTime fecha,
    @Schema(description = "Tipo de movimiento", example = "RETIRO") TipoMovimiento tipoMovimiento,
    @Schema(description = "Valor con signo (credito +, debito -)", example = "-575.00") BigDecimal valor,
    @Schema(description = "Saldo disponible resultante", example = "1425.00") BigDecimal saldo) {}
