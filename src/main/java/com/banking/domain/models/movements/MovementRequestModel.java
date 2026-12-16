package com.banking.domain.models.movements;

import com.banking.domain.entity.TipoMovimiento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Request Model de registro de movimiento. El valor de la peticion siempre
 * es positivo; el signo lo define el tipo (credito positivo, debito
 * negativo).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record MovementRequestModel(
    @NotBlank String numeroCuenta,
    @NotNull TipoMovimiento tipoMovimiento,
    @NotNull @Positive BigDecimal valor) {}
