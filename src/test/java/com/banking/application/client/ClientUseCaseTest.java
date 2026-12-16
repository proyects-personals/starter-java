package com.banking.application.client;

import com.banking.application.repositories.client.ClientRepositoryAbstract;
import com.banking.application.shared.exception.ClienteNoEncontradoException;
import com.banking.application.use_cases.client.ClientUseCase;
import com.banking.domain.models.client.ClientRequestModel;
import com.banking.domain.models.client.ClientResponseModel;
import com.banking.domain.models.client.ClientUpdateRequestModel;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de los casos de uso de clientes (sin Spring context).
 * El use case se prueba contra el contrato abstracto del repository.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class ClientUseCaseTest {

  @Mock
  private ClientRepositoryAbstract clientRepository;

  private ClientUseCase clientUseCase;

  @BeforeEach
  void setUp() {
    clientUseCase = new ClientUseCase(clientRepository);
  }

  private ClientRequestModel request() {
    return new ClientRequestModel("Jose Lema", "Otavalo sn y principal", "098254785", "1234", null);
  }

  @Test
  @DisplayName("Crear cliente correctamente")
  void crearClienteCorrectamente() {
    when(clientRepository.guardar(any(ClientRequestModel.class), anyString()))
        .thenReturn(new ClientResponseModel(1L, "Jose Lema", "Otavalo sn y principal", "098254785", true));

    ClientResponseModel response = clientUseCase.crear(request());

    assertThat(response.nombre()).isEqualTo("Jose Lema");
    assertThat(response.estado()).isTrue();
  }

  @Test
  @DisplayName("Rechazar contrasena con menos de 4 caracteres")
  void rechazarContrasenaCorta() {
    var request = new ClientRequestModel("Inactivo", "Dir", "0999", "123", null);

    assertThatThrownBy(() -> clientUseCase.crear(request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("4 caracteres");
  }

  @Test
  @DisplayName("Cliente inexistente lanza ClienteNoEncontradoException")
  void clienteInexistente() {
    when(clientRepository.buscarPorId(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> clientUseCase.porId(99L))
        .isInstanceOf(ClienteNoEncontradoException.class)
        .hasMessageContaining("99");
  }

  @Test
  @DisplayName("Actualizar cliente delega en el repository")
  void actualizarCliente() {
    when(clientRepository.actualizar(eq(1L), any(ClientUpdateRequestModel.class)))
        .thenReturn(new ClientResponseModel(1L, "Nuevo Nombre", "Nueva Direccion", "098254785", true));

    ClientResponseModel response =
        clientUseCase.actualizar(1L, new ClientUpdateRequestModel("Nuevo Nombre", "Nueva Direccion", "098254785"));

    assertThat(response.nombre()).isEqualTo("Nuevo Nombre");
  }
}
