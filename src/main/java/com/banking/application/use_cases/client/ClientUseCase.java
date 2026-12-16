package com.banking.application.use_cases.client;

import com.banking.application.repositories.client.ClientRepositoryAbstract;
import com.banking.application.shared.exception.ClienteNoEncontradoException;
import com.banking.domain.constants.MensajesNegocio;
import com.banking.domain.constants.ReglasNegocio;
import com.banking.domain.models.client.ClientRequestModel;
import com.banking.domain.models.client.ClientResponseModel;
import com.banking.domain.models.client.ClientUpdateRequestModel;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Casos de uso del modulo client: crear, consultar, actualizar y cambiar
 * estado. Valida los datos de entrada y de salida, y coordina la operacion
 * invocando al repository del modulo.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Service
public class ClientUseCase {

  private final ClientRepositoryAbstract clientRepository;

  public ClientUseCase(ClientRepositoryAbstract clientRepository) {
    this.clientRepository = clientRepository;
  }

  @Transactional
  public ClientResponseModel crear(ClientRequestModel request) {
    validarEntrada(request);
    ClientResponseModel response = clientRepository.guardar(request, request.contrasena());
    validarSalida(response);
    return response;
  }

  @Transactional(readOnly = true)
  public ClientResponseModel porId(Long clienteId) {
    return clientRepository
        .buscarPorId(clienteId)
        .orElseThrow(() -> new ClienteNoEncontradoException(clienteId));
  }

  @Transactional(readOnly = true)
  public Page<ClientResponseModel> listar(Pageable pageable, boolean soloActivos) {
    return clientRepository.listar(pageable, soloActivos);
  }

  @Transactional
  public ClientResponseModel actualizar(Long clienteId, ClientUpdateRequestModel request) {
    if (request == null || request.nombre() == null || request.nombre().isBlank()) {
      throw new IllegalArgumentException("El nombre del cliente es obligatorio");
    }
    ClientResponseModel response = clientRepository.actualizar(clienteId, request);
    validarSalida(response);
    return response;
  }

  @Transactional
  public ClientResponseModel cambiarEstado(Long clienteId, boolean estado) {
    ClientResponseModel response = clientRepository.cambiarEstado(clienteId, estado);
    validarSalida(response);
    return response;
  }

  private void validarEntrada(ClientRequestModel request) {
    if (request.nombre() == null || request.nombre().isBlank()) {
      throw new IllegalArgumentException(MensajesNegocio.NOMBRE_OBLIGATORIO);
    }
    if (request.contrasena() == null || request.contrasena().length() < ReglasNegocio.CONTRASENA_MIN) {
      throw new IllegalArgumentException(MensajesNegocio.CONTRASENA_CORTA);
    }
  }

  private void validarSalida(ClientResponseModel response) {
    if (response == null || response.clienteId() == null) {
      throw new IllegalStateException("La operacion no devolvio un cliente valido");
    }
  }
}
