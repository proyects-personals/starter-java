package com.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicacion principal del sistema bancario. Arquitectura por capas:
 * domain -> application <- infrastructure, expuesta por api.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@SpringBootApplication
public class BankingApplication {

  public static void main(String[] args) {
    SpringApplication.run(BankingApplication.class, args);
  }
}
