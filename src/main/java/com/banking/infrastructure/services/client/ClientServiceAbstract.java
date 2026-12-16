package com.banking.infrastructure.services.client;

import com.banking.domain.entity.ClienteEntity;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Contrato de las operaciones de persistencia del modulo client. El
 * repository de application depende de este servicio abstracto.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public abstract class ClientServiceAbstract {

  /** Persiste o actualiza el cliente; la contrasena plana se cifra aqui. */
  public abstract ClienteEntity guardar(ClienteEntity cliente, String contrasenaPlana);

  public abstract Optional<ClienteEntity> buscarPorId(Long clienteId);

  public abstract Page<ClienteEntity> listar(Pageable pageable, boolean soloActivos);
}
