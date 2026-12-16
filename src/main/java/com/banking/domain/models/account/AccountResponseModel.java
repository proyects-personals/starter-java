package com.banking.domain.models.account;

import com.banking.domain.entity.TipoCuenta;

import java.math.BigDecimal;

/**
 * Response Model de cuenta. El saldo disponible se calcula con los
 * movimientos registrados.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record AccountResponseModel(
    String numeroCuenta,
    Long clienteId,
    TipoCuenta tipoCuenta,
    BigDecimal saldoInicial,
    BigDecimal saldoDisponible,
    Boolean estado) {}
