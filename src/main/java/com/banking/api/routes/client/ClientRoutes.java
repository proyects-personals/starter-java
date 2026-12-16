package com.banking.api.routes.client;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registro de rutas del modulo client. Los endpoints se declaran en
 * ClientController con anotaciones Spring MVC; esta clase documenta la
 * base comun de rutas del modulo y reserva el punto de extension para
 * registros programaticos.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Configuration
public class ClientRoutes implements WebMvcConfigurer {

  /** Base de las rutas del modulo client. */
  public static final String BASE = "/api/v1/clientes";
}
