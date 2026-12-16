package com.banking.domain.models.movements;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response Model del estado de cuenta de un cliente: cuentas asociadas con
 * sus saldos, movimientos del periodo y totales de creditos y debitos.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public record MovementReportModel(
    Long clienteId,
    String nombreCliente,
    LocalDateTime fechaInicio,
    LocalDateTime fechaFin,
    List<CuentaResumen> cuentas,
    List<MovementResponseModel> movimientos,
    BigDecimal totalCreditos,
    BigDecimal totalDebitos,
    BigDecimal saldoTotal) {

  /**
   * Resumen de una cuenta dentro del estado de cuenta.
   */
  public record CuentaResumen(
      String numeroCuenta,
      String tipoCuenta,
      BigDecimal saldoInicial,
      BigDecimal saldoDisponible,
      Boolean estado) {}
}
