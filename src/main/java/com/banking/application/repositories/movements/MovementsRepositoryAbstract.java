package com.banking.application.repositories.movements;

import com.banking.domain.models.movements.MovementListItemModel;
import com.banking.domain.models.movements.MovementRequestModel;
import com.banking.domain.models.movements.MovementResponseModel;
import com.banking.domain.models.movements.MovementUpdateRequestModel;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Contrato del repository del modulo movements. El use case depende de esta
 * clase abstracta y no de su implementacion concreta.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public abstract class MovementsRepositoryAbstract {

  /** Registra un movimiento: valida saldo, aplica el signo y calcula el saldo resultante. */
  public abstract MovementResponseModel registrar(MovementRequestModel request);

  /** Edita un movimiento: revierte el original y aplica el nuevo tipo/valor. */
  public abstract MovementResponseModel editar(Long movimientoId, MovementUpdateRequestModel request);

  /** Elimina un movimiento si el saldo resultante no queda negativo. */
  public abstract void eliminar(Long movimientoId);

  public abstract MovementResponseModel buscarPorId(Long movimientoId);

  public abstract Page<MovementResponseModel> listar(Pageable pageable);

  public abstract Page<MovementResponseModel> listarPorCuenta(String numeroCuenta, Pageable pageable);

  /** Listado por cliente y rango de fechas (caso de uso 5). */
  public abstract List<MovementListItemModel> listarPorCliente(Long clienteId, LocalDateTime inicio, LocalDateTime fin);

  /** Estado de cuenta del cliente en un rango de fechas. */
  public abstract com.banking.domain.models.movements.MovementReportModel reporte(
      Long clienteId, LocalDateTime inicio, LocalDateTime fin);

  /** Renderiza el estado de cuenta en PDF (detalle tecnico delegado a infrastructure). */
  public abstract byte[] reportePdf(Long clienteId, LocalDateTime inicio, LocalDateTime fin);

  /**
   * Registra el deposito de apertura de una cuenta nueva: queda trazado en
   * movimientos con el valor del saldo inicial, sin sumarlo al saldo (el
   * saldo_actual ya es el saldo_inicial al crear).
   */
  public abstract void registrarApertura(
      com.banking.domain.entity.CuentaEntity cuenta, java.math.BigDecimal saldoInicial);
}
