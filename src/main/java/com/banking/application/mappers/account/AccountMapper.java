package com.banking.application.mappers.account;

import com.banking.domain.entity.CuentaEntity;
import com.banking.domain.entity.SaldoEntity;
import com.banking.domain.models.account.AccountRequestModel;
import com.banking.domain.models.account.AccountResponseModel;
import com.banking.domain.models.account.AccountUpdateRequestModel;

import org.springframework.stereotype.Component;

/**
 * Mapper del modulo account: transforma Request Models en CuentaEntity y
 * CuentaEntity en Response Models. Centraliza las conversiones; no contiene
 * logica de negocio ni accede a la base de datos.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Component
public class AccountMapper {

  /** Convierte el Request Model de creacion en una entidad nueva (sin cliente). */
  public CuentaEntity toEntity(AccountRequestModel request) {
    CuentaEntity entity = new CuentaEntity();
    entity.setNumeroCuenta(request.numeroCuenta());
    entity.setTipoCuenta(request.tipoCuenta());
    // La fila de saldo (tabla relacionada) nace con el saldo inicial.
    SaldoEntity saldo = new SaldoEntity();
    saldo.setSaldoInicial(request.saldoInicial());
    saldo.setSaldoActual(request.saldoInicial());
    entity.setSaldo(saldo);
    entity.setEstado(Boolean.TRUE);
    return entity;
  }

  /** Aplica los datos de actualizacion sobre una entidad existente. */
  public void updateEntity(CuentaEntity entity, AccountUpdateRequestModel request) {
    if (request.tipoCuenta() != null) {
      entity.setTipoCuenta(request.tipoCuenta());
    }
    if (request.estado() != null) {
      entity.setEstado(request.estado());
    }
  }

  /** Convierte la entidad persistida en el Response Model (saldo desde la tabla saldo). */
  public AccountResponseModel toResponseModel(CuentaEntity entity) {
    var cliente = entity.getCliente();
    return new AccountResponseModel(
        entity.getNumeroCuenta(),
        cliente != null
            ? new com.banking.domain.models.client.ClientResponseModel(
                cliente.getPersonaId(),
                cliente.getNombre(),
                cliente.getDireccion(),
                cliente.getTelefono(),
                cliente.getEstado())
            : null,
        entity.getTipoCuenta(),
        entity.getSaldo() != null ? entity.getSaldo().getSaldoInicial() : null,
        entity.getSaldo() != null ? entity.getSaldo().getSaldoActual() : null,
        entity.getEstado());
  }
}
