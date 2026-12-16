package com.banking.domain.models.movements;

import com.banking.domain.entity.TipoMovimiento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response Model de movimiento. El valor lleva signo: credito (deposito)
 * positivo, debito (retiro) negativo. El saldo es el disponible resultante.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record MovementResponseModel(
    Long movimientoId,
    String numeroCuenta,
    LocalDateTime fecha,
    TipoMovimiento tipoMovimiento,
    BigDecimal valor,
    BigDecimal saldo) {}
