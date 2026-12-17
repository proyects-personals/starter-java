package com.banking.application.repositories.movements;

import com.banking.application.mappers.movements.MovementsMapper;
import com.banking.application.shared.exception.CuentaNoEncontradaException;
import com.banking.application.shared.exception.MovimientoNoEncontradoException;
import com.banking.application.shared.exception.SaldoNoDisponibleException;
import com.banking.application.shared.exception.TransaccionInvalidaException;
import com.banking.domain.entity.CuentaEntity;
import com.banking.domain.entity.MovimientoEntity;
import com.banking.domain.entity.TipoMovimiento;
import com.banking.domain.models.movements.MovementListItemModel;
import com.banking.domain.models.movements.MovementReportModel;
import com.banking.domain.models.movements.MovementRequestModel;
import com.banking.domain.models.movements.MovementResponseModel;
import com.banking.domain.models.movements.MovementUpdateRequestModel;
import com.banking.infrastructure.services.account.AccountServiceAbstract;
import com.banking.infrastructure.services.account.SaldoServiceAbstract;
import com.banking.infrastructure.services.client.ClientServiceAbstract;
import com.banking.infrastructure.services.movements.MovementsServiceAbstract;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository del modulo movements: contiene la logica de negocio (saldo
 * disponible, signo de los valores, validaciones de retiro), usa el
 * MovementsMapper para las conversiones y delega la persistencia a los
 * servicios abstractos de infrastructure.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Component
@Transactional
public class MovementsRepository extends MovementsRepositoryAbstract {

  private final MovementsServiceAbstract movementsService;
  private final AccountServiceAbstract accountService;
  private final ClientServiceAbstract clientService;
  private final SaldoServiceAbstract saldoService;
  private final MovementsMapper movementsMapper;
  private final com.banking.infrastructure.report.ReportePdfGenerator pdfGenerator;

  public MovementsRepository(
      MovementsServiceAbstract movementsService,
      AccountServiceAbstract accountService,
      ClientServiceAbstract clientService,
      SaldoServiceAbstract saldoService,
      MovementsMapper movementsMapper,
      com.banking.infrastructure.report.ReportePdfGenerator pdfGenerator) {
    this.movementsService = movementsService;
    this.accountService = accountService;
    this.clientService = clientService;
    this.saldoService = saldoService;
    this.movementsMapper = movementsMapper;
    this.pdfGenerator = pdfGenerator;
  }

  @Override
  public MovementResponseModel registrar(MovementRequestModel request) {
    CuentaEntity cuenta = cuentaActiva(request.numeroCuenta());

    BigDecimal saldoDisponible = accountService.saldoDisponible(request.numeroCuenta());
    BigDecimal valorAbsoluto = request.valor();
    BigDecimal nuevoSaldo =
        switch (request.tipoMovimiento()) {
          case DEPOSITO -> saldoDisponible.add(valorAbsoluto);
          case RETIRO -> {
            if (saldoDisponible.compareTo(valorAbsoluto) < 0) {
              throw new SaldoNoDisponibleException();
            }
            yield saldoDisponible.subtract(valorAbsoluto);
          }
        };

    BigDecimal valorConSigno =
        request.tipoMovimiento() == TipoMovimiento.RETIRO ? valorAbsoluto.negate() : valorAbsoluto;

    MovimientoEntity movimiento = movementsMapper.toEntity(request, valorConSigno);
    movimiento.setCuenta(cuenta);
    // FK saldo_id: la fila de saldo vigente de la cuenta al operar. Si la
    // cuenta cargada no la tiene hidratada, se recupera del servicio.
    com.banking.domain.entity.SaldoEntity saldoVigente = cuenta.getSaldo();
    if (saldoVigente == null) {
      saldoVigente =
          saldoService
              .buscarPorNumeroCuenta(cuenta.getNumeroCuenta())
              .orElseThrow(
                  () ->
                      new com.banking.application.shared.exception.TransaccionInvalidaException(
                          "La cuenta no tiene una fila de saldo asociada"));
      cuenta.setSaldo(saldoVigente);
    }
    movimiento.setSaldoRef(saldoVigente);
    MovimientoEntity guardado = movementsService.guardar(movimiento);

    // El saldo queda persistido y actualizado en la tabla saldo (unica
    // fuente del saldo vigente y de los totales).
    actualizarFilaSaldo(cuenta, nuevoSaldo);

    return movementsMapper.toResponseModel(guardado);
  }

  @Override
  public void registrarApertura(CuentaEntity cuenta, BigDecimal saldoInicial) {
    if (saldoInicial == null || saldoInicial.signum() <= 0) {
      return;
    }

    // La fila de saldo vigente de la cuenta recien creada.
    com.banking.domain.entity.SaldoEntity saldoVigente =
        saldoService
            .buscarPorNumeroCuenta(cuenta.getNumeroCuenta())
            .orElseThrow(
                () ->
                    new com.banking.application.shared.exception.TransaccionInvalidaException(
                        "La cuenta no tiene una fila de saldo asociada"));

    // El deposito de apertura registra el saldo inicial con su valor (no lo
    // suma: el saldo_actual ya es el saldo_inicial al crear la cuenta).
    MovimientoEntity apertura = new MovimientoEntity();
    apertura.setCuenta(cuenta);
    apertura.setSaldoRef(saldoVigente);
    apertura.setFecha(java.time.LocalDateTime.now());
    apertura.setTipoMovimiento(TipoMovimiento.DEPOSITO);
    apertura.setValor(saldoInicial);
    movementsService.guardar(apertura);

    // Los totales de creditos incluyen el deposito de apertura; el
    // saldo_actual no cambia (ya es el saldo_inicial).
    actualizarFilaSaldo(cuenta, saldoVigente.getSaldoActual());
  }
  @Override
  public MovementResponseModel editar(Long movimientoId, MovementUpdateRequestModel request) {
    MovimientoEntity original =
        movementsService
            .buscarPorId(movimientoId)
            .orElseThrow(() -> new MovimientoNoEncontradoException(movimientoId));

    cuentaActiva(original.getCuenta().getNumeroCuenta());

    // Saldo disponible sin contar el movimiento original (efecto revertido).
    BigDecimal saldoRevertido = saldoSinElMovimiento(original);

    BigDecimal nuevoValor = request.valor();
    BigDecimal saldoFinal =
        switch (request.tipoMovimiento()) {
          case DEPOSITO -> saldoRevertido.add(nuevoValor);
          case RETIRO -> {
            if (saldoRevertido.compareTo(nuevoValor) < 0) {
              throw new SaldoNoDisponibleException();
            }
            yield saldoRevertido.subtract(nuevoValor);
          }
        };

    BigDecimal valorConSigno =
        request.tipoMovimiento() == TipoMovimiento.RETIRO ? nuevoValor.negate() : nuevoValor;
    movementsMapper.updateEntity(original, request, valorConSigno);

    // FK saldo_id: referencia fresca a la fila de saldo vigente.
    CuentaEntity cuenta = original.getCuenta();
    original.setSaldoRef(cuenta.getSaldo());
    MovimientoEntity guardado = movementsService.guardar(original);

    // La edicion recalcula y persiste el saldo vigente en la tabla saldo
    // (unica fuente del saldo): revierte el efecto del valor original y
    // aplica el del nuevo.
    actualizarFilaSaldo(cuenta, saldoRevertido.add(valorConSigno));

    return movementsMapper.toResponseModel(guardado);
  }

  @Override
  public void eliminar(Long movimientoId) {
    MovimientoEntity original =
        movementsService
            .buscarPorId(movimientoId)
            .orElseThrow(() -> new MovimientoNoEncontradoException(movimientoId));

    // Si al quitar el movimiento el saldo quedaria negativo, la cuenta tuvo
    // retiros cubiertos por este deposito: se rechaza para no romper la
    // consistencia.
    BigDecimal saldoRevertido = saldoSinElMovimiento(original);
    if (saldoRevertido.compareTo(BigDecimal.ZERO) < 0) {
      throw TransaccionInvalidaException.eliminacionSaldoNegativo();
    }

    // FK saldo_id: referencia fresca a la fila de saldo vigente.
    CuentaEntity cuenta = original.getCuenta();
    original.setSaldoRef(cuenta.getSaldo());
    movementsService.eliminar(movimientoId);

    // La eliminacion revierte su efecto y persiste el saldo vigente en la
    // tabla saldo (unica fuente del saldo).
    BigDecimal saldoFinal = saldoRevertido;
    actualizarFilaSaldo(cuenta, saldoFinal);
  }

  @Override
  @Transactional(readOnly = true)
  public MovementResponseModel buscarPorId(Long movimientoId) {
    return movementsService
        .buscarPorId(movimientoId)
        .map(movementsMapper::toResponseModel)
        .orElseThrow(() -> new MovimientoNoEncontradoException(movimientoId));
  }

  @Override
  @Transactional(readOnly = true)
  public Page<MovementResponseModel> listar(Pageable pageable) {
    return movementsService.listar(pageable).map(movementsMapper::toResponseModel);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<MovementResponseModel> listarPorCuenta(String numeroCuenta, Pageable pageable) {
    return movementsService.listarPorCuenta(numeroCuenta, pageable).map(movementsMapper::toResponseModel);
  }

  @Override
  @Transactional(readOnly = true)
  public List<MovementListItemModel> listarPorCliente(Long clienteId, LocalDateTime inicio, LocalDateTime fin) {
    var cliente =
        clientService
            .buscarPorId(clienteId)
            .orElseThrow(() -> new com.banking.application.shared.exception.ClienteNoEncontradoException(clienteId));

    List<MovementListItemModel> filas = new ArrayList<>();

    for (CuentaEntity cuenta : accountService.listarPorCliente(clienteId, Pageable.unpaged())) {
      List<MovimientoEntity> movimientos =
          new ArrayList<>(movementsService.listarTodosPorCuenta(cuenta.getNumeroCuenta()));

      if (inicio != null) {
        movimientos.removeIf(m -> m.getFecha().isBefore(inicio));
      }
      if (fin != null) {
        movimientos.removeIf(m -> m.getFecha().isAfter(fin));
      }

      // Saldo disponible acumulado: saldo inicial (de la tabla saldo) mas
      // los movimientos previos.
      BigDecimal saldoAcumulado = cuenta.getSaldo().getSaldoInicial();
      movimientos.sort(Comparator.comparing(MovimientoEntity::getFecha));

      for (MovimientoEntity m : movimientos) {
        saldoAcumulado = saldoAcumulado.add(m.getValor());
        filas.add(
            new MovementListItemModel(
                m.getFecha().toLocalDate(),
                cliente.getNombre(),
                cuenta.getNumeroCuenta(),
                cuenta.getTipoCuenta().name(),
                cuenta.getSaldo().getSaldoInicial(),
                cuenta.getEstado(),
                m.getValor(),
                saldoAcumulado));
      }
    }

    filas.sort(Comparator.comparing(MovementListItemModel::fecha));
    return filas;
  }

  @Override
  @Transactional(readOnly = true)
  public MovementReportModel reporte(Long clienteId, LocalDateTime inicio, LocalDateTime fin) {
    // Periodo por defecto: ultimo mes (igual que el caso de uso original).
    LocalDateTime inicioEfectivo = inicio != null ? inicio : LocalDateTime.now().minusMonths(1);
    LocalDateTime finEfectivo = fin != null ? fin : LocalDateTime.now();

    var cliente =
        clientService
            .buscarPorId(clienteId)
            .orElseThrow(() -> new com.banking.application.shared.exception.ClienteNoEncontradoException(clienteId));

    List<CuentaEntity> cuentas =
        accountService.listarPorCliente(clienteId, Pageable.unpaged()).getContent();

    List<MovementReportModel.CuentaResumen> resumenCuentas =
        cuentas.stream()
            .map(
                c ->
                    new MovementReportModel.CuentaResumen(
                        c.getNumeroCuenta(),
                        c.getTipoCuenta().name(),
                        c.getSaldo() != null ? c.getSaldo().getSaldoInicial() : null,
                        accountService.saldoDisponible(c.getNumeroCuenta()),
                        c.getEstado()))
            .toList();

    // Movimientos del periodo en todas las cuentas del cliente.
    List<MovementResponseModel> movimientos = new ArrayList<>();
    BigDecimal totalCreditos = BigDecimal.ZERO;
    BigDecimal totalDebitos = BigDecimal.ZERO;

    for (CuentaEntity cuenta : cuentas) {
      Page<MovimientoEntity> page =
          movementsService.buscarConFiltros(
              inicioEfectivo, finEfectivo, cuenta.getNumeroCuenta(), null, Pageable.unpaged());
      for (MovimientoEntity m : page.getContent()) {
        movimientos.add(movementsMapper.toResponseModel(m));
        if (m.getTipoMovimiento() == TipoMovimiento.DEPOSITO) {
          totalCreditos = totalCreditos.add(m.getValor());
        } else {
          totalDebitos = totalDebitos.add(m.getValor().abs());
        }
      }
    }

    BigDecimal saldoTotal =
        cuentas.stream()
            .map(c -> accountService.saldoDisponible(c.getNumeroCuenta()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    return new MovementReportModel(
        clienteId,
        cliente.getNombre(),
        inicioEfectivo,
        finEfectivo,
        resumenCuentas,
        movimientos,
        totalCreditos,
        totalDebitos,
        saldoTotal);
  }

  @Override
  @Transactional(readOnly = true)
  public byte[] reportePdf(Long clienteId, LocalDateTime inicio, LocalDateTime fin) {
    return pdfGenerator.generar(reporte(clienteId, inicio, fin));
  }

  /** La cuenta debe existir y estar activa para operar. */
  private CuentaEntity cuentaActiva(String numeroCuenta) {
    CuentaEntity cuenta =
        accountService
            .buscarPorNumero(numeroCuenta)
            .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
    if (!Boolean.TRUE.equals(cuenta.getEstado())) {
      throw TransaccionInvalidaException.cuentaInactiva();
    }
    return cuenta;
  }

  /** Saldo disponible de la cuenta sin contar el movimiento indicado. */
  private BigDecimal saldoSinElMovimiento(MovimientoEntity original) {
    BigDecimal saldoDisponible = accountService.saldoDisponible(original.getCuenta().getNumeroCuenta());
    // El valor ya lleva signo: restarlo revierte su efecto.
    return saldoDisponible.subtract(original.getValor());
  }

  /**
   * Actualiza la fila de saldo de la tabla relacionada saldo (PK saldo_id,
   * FK numero_cuenta), unica fuente del saldo: saldo_actual vigente y
   * totales de creditos y debitos recalculados desde los movimientos
   * vigentes, de modo que siempre se cumple saldo_actual = saldo_inicial +
   * creditos - debitos.
   */
  private void actualizarFilaSaldo(CuentaEntity cuenta, BigDecimal saldoFinal) {
    String numero = cuenta.getNumeroCuenta();
    com.banking.domain.entity.SaldoEntity saldo =
        saldoService
            .buscarPorNumeroCuenta(numero)
            .orElseGet(() -> {
              com.banking.domain.entity.SaldoEntity nuevo =
                  new com.banking.domain.entity.SaldoEntity();
              nuevo.setCuenta(cuenta);
              nuevo.setSaldoInicial(saldoFinal);
              return nuevo;
            });
    saldo.setSaldoActual(saldoFinal);
    saldo.setTotalCreditos(movementsService.totalCreditos(numero));
    saldo.setTotalDebitos(movementsService.totalDebitos(numero));
    saldoService.guardar(saldo);
    cuenta.setSaldo(saldo);
  }
}
