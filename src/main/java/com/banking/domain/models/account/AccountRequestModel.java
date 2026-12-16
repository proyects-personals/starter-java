package com.banking.domain.models.account;

import com.banking.domain.entity.TipoCuenta;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Request Model de creacion de cuenta. El numero de cuenta lo genera el use
 * case (10 digitos unicos) y viaja en el campo numeroCuenta.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record AccountRequestModel(
    @NotNull Long clienteId,
    @NotNull TipoCuenta tipoCuenta,
    @NotNull @PositiveOrZero BigDecimal saldoInicial,
    String numeroCuenta) {}
