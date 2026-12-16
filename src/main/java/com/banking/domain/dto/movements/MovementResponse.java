package com.banking.domain.dto.movements;

import com.banking.domain.dto.account.AccountResponse;
import com.banking.domain.entity.TipoMovimiento;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO HTTP de respuesta de movimiento. La cuenta va anidada como objeto
 * (con su cliente) y el saldo es el disponible resultante de la fila de
 * saldo referenciada.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Schema(description = "Movimiento bancario registrado", example = """
    {
      "movimientoId": 1,
      "cuenta": {
        "numeroCuenta": "478758",
        "cliente": {
          "clienteId": 1,
          "nombre": "Jose Lema",
          "direccion": "Otavalo sn y principal",
          "telefono": "098254785",
          "estado": true
        },
        "tipoCuenta": "AHORROS",
        "saldoInicial": 2000.00,
        "saldoDisponible": 1425.00,
        "estado": true
      },
      "fecha": "2026-12-16T08:16:10",
      "tipoMovimiento": "RETIRO",
      "valor": -575.00,
      "saldo": 1425.00
    }""")
public record MovementResponse(
    @Schema(description = "Id del movimiento", example = "1") Long movimientoId,
    @Schema(description = "Cuenta del movimiento (objeto anidado con su cliente)")
    AccountResponse cuenta,
    @Schema(description = "Fecha y hora de la operacion") LocalDateTime fecha,
    @Schema(description = "Tipo de movimiento", example = "RETIRO") TipoMovimiento tipoMovimiento,
    @Schema(description = "Valor con signo (credito +, debito -)", example = "-575.00") BigDecimal valor,
    @Schema(description = "Saldo disponible resultante (de la tabla saldo)", example = "1425.00") BigDecimal saldo) {}
