package com.banking.application.repositories.client;

import com.banking.domain.models.client.ClientRequestModel;
import com.banking.domain.models.client.ClientResponseModel;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Contrato del repository del modulo client. El use case depende de esta
 * clase abstracta y no de su implementacion concreta.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public abstract class ClientRepositoryAbstract {

  /** Crea o actualiza un cliente y devuelve el Response Model persistido. */
  public abstract ClientResponseModel guardar(ClientRequestModel request, String contrasenaPlana);

  /** Actualiza los datos de un cliente existente. */
  public abstract ClientResponseModel actualizar(
      Long clienteId, com.banking.domain.models.client.ClientUpdateRequestModel request);

  /** Cambia el estado (activar/desactivar) de un cliente. */
  public abstract ClientResponseModel cambiarEstado(Long clienteId, boolean estado);

  public abstract Optional<ClientResponseModel> buscarPorId(Long clienteId);

  public abstract Page<ClientResponseModel> listar(Pageable pageable, boolean soloActivos);
}
