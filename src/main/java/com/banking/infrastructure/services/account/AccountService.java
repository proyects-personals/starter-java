package com.banking.infrastructure.services.account;

import com.banking.domain.entity.CuentaEntity;
import com.banking.domain.entity.SaldoEntity;
import com.banking.infrastructure.persistence.ClienteJpaRepository;
import com.banking.infrastructure.persistence.CuentaJpaRepository;
import com.banking.infrastructure.persistence.SaldoJpaRepository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio concreto de persistencia de cuentas con Spring Data JPA. Solo
 * ejecuta operaciones tecnicas: consultas, inserciones y actualizaciones;
 * sin reglas de negocio. El saldo disponible se calcula con los
 * movimientos registrados.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Service
@Transactional
public class AccountService extends AccountServiceAbstract {

  private final CuentaJpaRepository jpa;
  private final ClienteJpaRepository clienteJpa;
  private final SaldoJpaRepository saldoJpa;

  public AccountService(
      CuentaJpaRepository jpa, ClienteJpaRepository clienteJpa, SaldoJpaRepository saldoJpa) {
    this.jpa = jpa;
    this.clienteJpa = clienteJpa;
    this.saldoJpa = saldoJpa;
  }

  @Override
  public CuentaEntity guardar(CuentaEntity cuenta) {
    CuentaEntity entity = jpa.findById(cuenta.getNumeroCuenta()).orElseGet(CuentaEntity::new);
    boolean nueva = entity.getNumeroCuenta() == null;
    entity.setNumeroCuenta(cuenta.getNumeroCuenta());
    entity.setTipoCuenta(cuenta.getTipoCuenta());
    entity.setSaldoInicial(cuenta.getSaldoInicial());
    entity.setEstado(cuenta.getEstado());
    entity.setCliente(cuenta.getCliente());
    if (nueva) {
      // Una cuenta nueva arranca con el saldo inicial como saldo actual.
      entity.setSaldoActual(entity.getSaldoInicial());
    } else if (cuenta.getSaldoActual() != null) {
      // Las actualizaciones (tipo/estado) preservan el saldo vigente.
      entity.setSaldoActual(cuenta.getSaldoActual());
    }

    // La cuenta se persiste primero (la FK saldo_id de cuenta apunta a la
    // fila de saldo, que se crea/actualiza a continuacion).
    CuentaEntity guardada = jpa.save(entity);

    // La fila de saldo (tabla relacionada, PK saldo_id) se crea junto con
    // la cuenta y se mantiene sincronizada en cada guardado.
    SaldoEntity saldo =
        saldoJpa
            .findByCuentaNumeroCuenta(guardada.getNumeroCuenta())
            .orElseGet(SaldoEntity::new);
    saldo.setCuenta(guardada);
    saldo.setSaldoInicial(guardada.getSaldoInicial());
    saldo.setSaldoActual(guardada.getSaldoActual());
    saldo = saldoJpa.save(saldo);
    guardada.setSaldo(saldo);

    return guardada;
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<CuentaEntity> buscarPorNumero(String numeroCuenta) {
    return jpa.findByNumeroCuenta(numeroCuenta);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<CuentaEntity> listar(Pageable pageable) {
    return jpa.findAll(pageable);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<CuentaEntity> listarPorCliente(Long clienteId, Pageable pageable) {
    return jpa.findByClienteId(clienteId, pageable);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existeNumero(String numeroCuenta) {
    return jpa.existsByNumeroCuenta(numeroCuenta);
  }

  @Override
  @Transactional(readOnly = true)
  public BigDecimal saldoDisponible(String numeroCuenta) {
    BigDecimal saldo = jpa.calcularSaldoDisponible(numeroCuenta);
    return saldo != null ? saldo : BigDecimal.ZERO;
  }

  @Override
  @Transactional(readOnly = true)
  public java.util.Optional<com.banking.domain.entity.ClienteEntity> buscarClienteOpcional(Long clienteId) {
    return clienteJpa.findById(clienteId);
  }
}
