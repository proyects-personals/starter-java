package com.banking.infrastructure.services;

import com.banking.domain.entity.ClienteEntity;
import com.banking.infrastructure.services.client.ClientServiceAbstract;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba de integracion con PostgreSQL real via Testcontainers: valida las
 * migraciones Flyway, la herencia JOINED Persona-Cliente (cliente_id como
 * PK propia) y la persistencia a traves del servicio de infrastructure.
 *
 * Requiere Docker en ejecucion.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Tag("integration")
@SpringBootTest
@Testcontainers
class ClientServiceIntegrationTest {

  @Container
  static PostgreSQLContainer<?> postgres =
      new PostgreSQLContainer<>("postgres:16-alpine")
          .withDatabaseName("banking_test")
          .withUsername("test")
          .withPassword("test");

  @DynamicPropertySource
  static void datasourceProps(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @Autowired
  private ClientServiceAbstract clientService;

  @Test
  void crearYBuscarClienteConHerenciaJoined() {
    ClienteEntity cliente = new ClienteEntity();
    cliente.setNombre("Steveen Cues");
    cliente.setGenero(com.banking.domain.entity.Genero.MASCULINO);
    cliente.setEdad(28);
    cliente.setIdentificacion("INTEG-001");
    cliente.setDireccion("Av. Siempre Viva 742");
    cliente.setTelefono("0999999999");
    cliente.setEstado(true);

    // La contrasena se cifra en el servicio de persistencia (BCrypt).
    ClienteEntity guardado = clientService.guardar(cliente, "Password123");

    // La PK personaId se genera: cliente hereda de persona con su propia clave.
    assertThat(guardado.getPersonaId()).isNotNull();
    assertThat(guardado.getContrasena()).isNotEqualTo("Password123").startsWith("$2");

    var porId = clientService.buscarPorId(guardado.getPersonaId());
    assertThat(porId).isPresent();
    assertThat(porId.get().getNombre()).isEqualTo("Steveen Cues");
    assertThat(porId.get().getIdentificacion()).isEqualTo("INTEG-001");
    assertThat(porId.get().getEstado()).isTrue();
  }
}
