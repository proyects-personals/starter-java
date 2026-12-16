package com.banking.api.shared.handler;

import com.banking.api.shared.response.ApiErrorResponse;
import com.banking.application.shared.exception.ClienteNoEncontradoException;
import com.banking.application.shared.exception.CuentaNoEncontradaException;
import com.banking.application.shared.exception.MovimientoNoEncontradoException;
import com.banking.application.shared.exception.NegocioException;
import com.banking.application.shared.exception.SaldoNoDisponibleException;
import com.banking.application.shared.exception.TransaccionInvalidaException;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;

/**
 * Manejo centralizado de excepciones con formato uniforme. Nunca expone
 * stack traces ni informacion sensible.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler({
    ClienteNoEncontradoException.class,
    CuentaNoEncontradaException.class,
    MovimientoNoEncontradoException.class
  })
  public ResponseEntity<ApiErrorResponse> notFound(RuntimeException ex, ServletWebRequest request) {
    return build(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage(), request, null);
  }

  @ExceptionHandler(SaldoNoDisponibleException.class)
  public ResponseEntity<ApiErrorResponse> insufficient(
      SaldoNoDisponibleException ex, ServletWebRequest request) {
    return build(HttpStatus.CONFLICT, "BUSINESS_ERROR", ex.getMessage(), request, null);
  }

  @ExceptionHandler(TransaccionInvalidaException.class)
  public ResponseEntity<ApiErrorResponse> invalid(
      TransaccionInvalidaException ex, ServletWebRequest request) {
    return build(HttpStatus.BAD_REQUEST, "BUSINESS_ERROR", ex.getMessage(), request, null);
  }

  @ExceptionHandler(NegocioException.class)
  public ResponseEntity<ApiErrorResponse> business(NegocioException ex, ServletWebRequest request) {
    return build(HttpStatus.BAD_REQUEST, "BUSINESS_ERROR", ex.getMessage(), request, null);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiErrorResponse> validation(
      MethodArgumentNotValidException ex, ServletWebRequest request) {
    List<String> details =
        ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .toList();
    return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Solicitud invalida", request, details);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiErrorResponse> unexpected(Exception ex, ServletWebRequest request) {
    // Mensaje generico: nunca se filtran detalles internos ni stack traces.
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Error interno del servidor", request, null);
  }

  private ResponseEntity<ApiErrorResponse> build(
      HttpStatus status, String error, String message, ServletWebRequest request, List<String> details) {
    return ResponseEntity.status(status)
        .body(new ApiErrorResponse(LocalDateTime.now(), status.value(), error, message, path(request), details));
  }

  private String path(ServletWebRequest request) {
    return request.getRequest().getRequestURI();
  }
}
