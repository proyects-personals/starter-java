package com.banking.domain.models.movements;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response Model del listado de movimientos por cliente y rango de fechas
 * (caso de uso 5). El formato coincide con el ejemplo del enunciado.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record MovementListItemModel(
    LocalDate fecha,
    String cliente,
    String numeroCuenta,
    String tipo,
    BigDecimal saldoInicial,
    Boolean estado,
    BigDecimal movimiento,
    BigDecimal saldoDisponible) {}
