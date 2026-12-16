package com.banking.api.routes.movements;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registro de rutas del modulo movements. Los endpoints se declaran en
 * MovementsController y ReportController con anotaciones Spring MVC; esta
 * clase documenta la base comun de rutas del modulo y reserva el punto de
 * extension para registros programaticos.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Configuration
public class MovementsRoutes implements WebMvcConfigurer {

  /** Base de las rutas del modulo movements. */
  public static final String BASE = "/api/v1/movimientos";

  /** Base de las rutas de reportes del modulo. */
  public static final String REPORTES = "/api/v1/reportes";
}
