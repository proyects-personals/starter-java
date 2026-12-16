package com.banking.api.controller.movements;

import com.banking.application.use_cases.movements.MovementsUseCase;
import com.banking.domain.entity.TipoMovimiento;
import com.banking.domain.models.movements.MovementResponseModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
 * Prueba de endpoint POST /api/v1/movimientos con MockMvc (capa api aislada).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@WebMvcTest(controllers = MovementsController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
class MovementsControllerWebTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private MovementsUseCase movementsUseCase;

  @Test
  void registrarMovimientoResponde201() throws Exception {
    when(movementsUseCase.registrar(any()))
        .thenReturn(
            new MovementResponseModel(
                1L,
                "478758",
                LocalDateTime.now(),
                TipoMovimiento.DEPOSITO,
                new BigDecimal("600.00"),
                new BigDecimal("700.00")));

    String body =
        """
        {
          "numeroCuenta": "478758",
          "tipoMovimiento": "DEPOSITO",
          "valor": 600.00
        }
        """;

    mockMvc
        .perform(post("/api/v1/movimientos").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.movimientoId").value(1))
        .andExpect(jsonPath("$.valor").value(600.00))
        .andExpect(jsonPath("$.saldo").value(700.00));
  }

  @Test
  void registrarMovimientoValorNegativoResponde400() throws Exception {
    String body =
        """
        {
          "numeroCuenta": "478758",
          "tipoMovimiento": "DEPOSITO",
          "valor": -10.00
        }
        """;

    mockMvc
        .perform(post("/api/v1/movimientos").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isBadRequest());
  }
}
