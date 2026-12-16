package com.banking.domain.models.movements;

import com.banking.domain.entity.TipoMovimiento;
import com.banking.domain.models.account.AccountResponseModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response Model de movimiento. La cuenta va anidada como objeto (no solo
 * su numero) y el saldo se deriva de la fila de saldo referenciada.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record MovementResponseModel(
    Long movimientoId,
    AccountResponseModel cuenta,
    LocalDateTime fecha,
    TipoMovimiento tipoMovimiento,
    BigDecimal valor,
    BigDecimal saldo) {}
