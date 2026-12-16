package com.banking.api.controller.client;

import com.banking.application.use_cases.client.ClientUseCase;
import com.banking.domain.models.client.ClientResponseModel;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de endpoint POST /api/v1/clientes con MockMvc (capa api aislada).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@WebMvcTest(controllers = ClientController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
class ClientControllerWebTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private ClientUseCase clientUseCase;

  @Test
  void crearClienteResponde201SinContrasena() throws Exception {
    when(clientUseCase.crear(any()))
        .thenReturn(new ClientResponseModel(1L, "Jose Lema", "Otavalo sn y principal", "098254785", true));

    String body =
        """
        {
          "nombre": "Jose Lema",
          "direccion": "Otavalo sn y principal",
          "telefono": "098254785",
          "contrasena": "1234",
          "estado": true
        }
        """;

    mockMvc
        .perform(post("/api/v1/clientes").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.clienteId").value(1))
        .andExpect(jsonPath("$.nombre").value("Jose Lema"))
        .andExpect(jsonPath("$.direccion").value("Otavalo sn y principal"))
        .andExpect(jsonPath("$.telefono").value("098254785"))
        .andExpect(jsonPath("$.estado").value(true))
        .andExpect(jsonPath("$.contrasena").doesNotExist())
        .andExpect(jsonPath("$.rol").doesNotExist());
  }

  @Test
  void crearClienteInvalidoResponde400() throws Exception {
    String body =
        """
        {
          "nombre": "",
          "direccion": "Dir",
          "telefono": "0999",
          "contrasena": "123"
        }
        """;

    mockMvc
        .perform(post("/api/v1/clientes").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
  }
}
