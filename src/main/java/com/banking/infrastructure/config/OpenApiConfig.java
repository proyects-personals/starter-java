package com.banking.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion de OpenAPI/Swagger: metadatos del API y servidores. Las APIs
 * son publicas, por lo que no se define ningun esquema de seguridad.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI bankingOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Banking API - Sistema de Gestion Bancaria")
                .description(
                    "API REST para administrar clientes, cuentas y movimientos financieros "
                        + "(depositos, retiros y reportes). APIs publicas: no requieren autenticacion. "
                        + "Errores uniformes {timestamp, status, error, message, path}.")
                .version("1.0.0")
                .contact(new Contact().name("Steveen Cues").email("steveen.cues@example.com"))
                .license(new License().name("MIT")))
        .servers(
            List.of(
                new Server().url("http://localhost:8080").description("Local (perfil dev)")));
  }
}
