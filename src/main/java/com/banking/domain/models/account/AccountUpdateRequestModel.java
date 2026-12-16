package com.banking.domain.models.account;

import com.banking.domain.entity.TipoCuenta;

/**
 * Request Model de actualizacion de cuenta. El saldo solo cambia por
 * movimientos, nunca por actualizacion directa.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record AccountUpdateRequestModel(TipoCuenta tipoCuenta, Boolean estado) {}
