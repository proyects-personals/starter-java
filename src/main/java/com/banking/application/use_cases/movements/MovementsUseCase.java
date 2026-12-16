package com.banking.application.use_cases.movements;

import com.banking.application.repositories.movements.MovementsRepositoryAbstract;
import com.banking.application.shared.exception.TransaccionInvalidaException;
import com.banking.domain.constants.MensajesNegocio;
import com.banking.domain.models.movements.MovementListItemModel;
import com.banking.domain.models.movements.MovementReportModel;
import com.banking.domain.models.movements.MovementRequestModel;
import com.banking.domain.models.movements.MovementResponseModel;
import com.banking.domain.models.movements.MovementUpdateRequestModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Casos de uso del modulo movements: registro (credito positivo, debito
 * negativo), edicion, eliminacion, consultas, listado por cliente y fechas
 * (caso de uso 5) y estado de cuenta. Valida los datos de entrada y de
 * salida, y coordina la operacion invocando al repository del modulo.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Service
public class MovementsUseCase {

  private final MovementsRepositoryAbstract movementsRepository;

  public MovementsUseCase(MovementsRepositoryAbstract movementsRepository) {
    this.movementsRepository = movementsRepository;
  }

  @Transactional
  public MovementResponseModel registrar(MovementRequestModel request) {
    validarValor(request.valor());
    MovementResponseModel response = movementsRepository.registrar(request);
    validarSalida(response);
    return response;
  }

  @Transactional
  public MovementResponseModel editar(Long movimientoId, MovementUpdateRequestModel request) {
    validarValor(request.valor());
    MovementResponseModel response = movementsRepository.editar(movimientoId, request);
    validarSalida(response);
    return response;
  }

  @Transactional
  public void eliminar(Long movimientoId) {
    movementsRepository.eliminar(movimientoId);
  }

  @Transactional(readOnly = true)
  public MovementResponseModel porId(Long movimientoId) {
    return movementsRepository.buscarPorId(movimientoId);
  }

  @Transactional(readOnly = true)
  public Page<MovementResponseModel> listar(Pageable pageable) {
    return movementsRepository.listar(pageable);
  }

  @Transactional(readOnly = true)
  public Page<MovementResponseModel> porCuenta(String numeroCuenta, Pageable pageable) {
    return movementsRepository.listarPorCuenta(numeroCuenta, pageable);
  }

  /** Caso de uso 5: listado por cliente y rango de fechas. */
  @Transactional(readOnly = true)
  public List<MovementListItemModel> listarPorCliente(Long clienteId, LocalDateTime inicio, LocalDateTime fin) {
    return movementsRepository.listarPorCliente(clienteId, inicio, fin);
  }

  /** Estado de cuenta del cliente en un rango de fechas. */
  @Transactional(readOnly = true)
  public MovementReportModel reporte(Long clienteId, LocalDateTime inicio, LocalDateTime fin) {
    return movementsRepository.reporte(clienteId, inicio, fin);
  }

  /** Estado de cuenta en PDF (el repository delega el renderizado a infrastructure). */
  @Transactional(readOnly = true)
  public byte[] reportePdf(Long clienteId, LocalDateTime inicio, LocalDateTime fin) {
    return movementsRepository.reportePdf(clienteId, inicio, fin);
  }

  private void validarValor(BigDecimal valor) {
    if (valor == null || valor.signum() <= 0) {
      throw new TransaccionInvalidaException(MensajesNegocio.VALOR_MAYOR_A_CERO);
    }
  }

  private void validarSalida(MovementResponseModel response) {
    if (response == null || response.movimientoId() == null) {
      throw new IllegalStateException("La operacion no devolvio un movimiento valido");
    }
  }
}
