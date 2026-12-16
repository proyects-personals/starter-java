package com.banking.application.repositories.client;

import com.banking.application.mappers.client.ClientMapper;
import com.banking.application.shared.exception.ClienteNoEncontradoException;
import com.banking.domain.entity.ClienteEntity;
import com.banking.domain.models.client.ClientRequestModel;
import com.banking.domain.models.client.ClientResponseModel;
import com.banking.infrastructure.services.client.ClientServiceAbstract;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository del modulo client: contiene la logica de negocio de las
 * operaciones del modulo, usa el ClientMapper para las conversiones y
 * delega la persistencia al ClientServiceAbstract de infrastructure.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Component
@Transactional
public class ClientRepository extends ClientRepositoryAbstract {

  private final ClientServiceAbstract clientService;
  private final ClientMapper clientMapper;

  public ClientRepository(ClientServiceAbstract clientService, ClientMapper clientMapper) {
    this.clientService = clientService;
    this.clientMapper = clientMapper;
  }

  @Override
  public ClientResponseModel guardar(ClientRequestModel request, String contrasenaPlana) {
    ClienteEntity entity = clientMapper.toEntity(request);
    ClienteEntity guardado = clientService.guardar(entity, contrasenaPlana);
    return clientMapper.toResponseModel(guardado);
  }

  @Override
  public ClientResponseModel actualizar(
      Long clienteId, com.banking.domain.models.client.ClientUpdateRequestModel request) {
    ClienteEntity actual =
        clientService.buscarPorId(clienteId).orElseThrow(() -> new ClienteNoEncontradoException(clienteId));
    clientMapper.updateEntity(actual, request);
    ClienteEntity guardado = clientService.guardar(actual, null);
    return clientMapper.toResponseModel(guardado);
  }

  @Override
  public ClientResponseModel cambiarEstado(Long clienteId, boolean estado) {
    ClienteEntity actual =
        clientService.buscarPorId(clienteId).orElseThrow(() -> new ClienteNoEncontradoException(clienteId));
    actual.setEstado(estado);
    ClienteEntity guardado = clientService.guardar(actual, null);
    return clientMapper.toResponseModel(guardado);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<ClientResponseModel> buscarPorId(Long clienteId) {
    return clientService.buscarPorId(clienteId).map(clientMapper::toResponseModel);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<ClientResponseModel> listar(Pageable pageable, boolean soloActivos) {
    return clientService.listar(pageable, soloActivos).map(clientMapper::toResponseModel);
  }
}
