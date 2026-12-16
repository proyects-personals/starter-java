package com.banking.domain.models.account;

import com.banking.domain.entity.TipoCuenta;
import com.banking.domain.models.client.ClientResponseModel;

import java.math.BigDecimal;

/**
 * Response Model de cuenta. El cliente va anidado como objeto (no solo su
 * id) y el saldo proviene de la tabla saldo (FK saldo_id).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record AccountResponseModel(
    String numeroCuenta,
    ClientResponseModel cliente,
    TipoCuenta tipoCuenta,
    BigDecimal saldoInicial,
    BigDecimal saldoDisponible,
    Boolean estado) {}
