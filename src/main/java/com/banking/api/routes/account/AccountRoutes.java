package com.banking.api.routes.account;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registro de rutas del modulo account. Los endpoints se declaran en
 * AccountController con anotaciones Spring MVC; esta clase documenta la
 * base comun de rutas del modulo y reserva el punto de extension para
 * registros programaticos.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Configuration
public class AccountRoutes implements WebMvcConfigurer {

  /** Base de las rutas del modulo account. */
  public static final String BASE = "/api/v1/cuentas";
}
