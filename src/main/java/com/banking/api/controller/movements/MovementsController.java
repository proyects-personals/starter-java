package com.banking.api.controller.movements;

import com.banking.application.use_cases.movements.MovementsUseCase;
import com.banking.domain.dto.account.AccountResponse;
import com.banking.domain.dto.client.ClientResponse;
import com.banking.domain.dto.movements.CreateMovementRequest;
import com.banking.domain.dto.movements.MovementResponse;
import com.banking.domain.dto.movements.UpdateMovementRequest;
import com.banking.domain.models.account.AccountResponseModel;
import com.banking.domain.models.movements.MovementListItemModel;
import com.banking.domain.models.movements.MovementRequestModel;
import com.banking.domain.models.movements.MovementResponseModel;
import com.banking.domain.models.movements.MovementUpdateRequestModel;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST de movimientos (CRUD completo). Recibe las peticiones
 * HTTP, transforma los DTOs HTTP en Request Models y ejecuta el caso de uso
 * correspondiente; sin logica de negocio y sin acceso a repositorios ni
 * servicios de infraestructura.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/movimientos")
@Tag(name = "Movimientos", description = "Depositos, retiros y consultas de movimientos")
public class MovementsController {

  private final MovementsUseCase movementsUseCase;

  public MovementsController(MovementsUseCase movementsUseCase) {
    this.movementsUseCase = movementsUseCase;
  }

  @PostMapping
  @Operation(
      summary = "Registrar movimiento",
      description =
          "Credito (deposito) positivo, debito (retiro) negativo; valida contra el saldo_actual de "
              + "la tabla saldo: si el valor del retiro supera el saldo_actual responde 409 \"Saldo no "
              + "disponible\" y el movimiento no se registra. La respuesta incluye la cuenta y su "
              + "cliente anidados como objetos.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Movimiento registrado"),
    @ApiResponse(responseCode = "400", description = "Valor invalido o cuenta inactiva"),
    @ApiResponse(responseCode = "404", description = "Cuenta no existe"),
    @ApiResponse(responseCode = "409", description = "Saldo no disponible")
  })
  public ResponseEntity<MovementResponse> registrar(@Valid @RequestBody CreateMovementRequest request) {
    // DTO HTTP -> Request Model -> Use Case.
    MovementRequestModel model =
        new MovementRequestModel(request.numeroCuenta(), request.tipoMovimiento(), request.valor());
    MovementResponseModel result = movementsUseCase.registrar(model);
    MovementResponse response = toDto(result);
    return ResponseEntity.created(URI.create("/api/v1/movimientos/" + response.movimientoId())).body(response);
  }

  @GetMapping
  @Operation(summary = "Listar movimientos")
  public ResponseEntity<Page<MovementResponse>> listar(@PageableDefault(size = 10, sort = "fecha") Pageable pageable) {
    return ResponseEntity.ok(movementsUseCase.listar(pageable).map(this::toDto));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Obtener movimiento por id")
  public ResponseEntity<MovementResponse> obtener(@PathVariable Long id) {
    return ResponseEntity.ok(toDto(movementsUseCase.porId(id)));
  }

  @GetMapping("/cuenta/{numeroCuenta}")
  @Operation(summary = "Movimientos de una cuenta")
  public ResponseEntity<Page<MovementResponse>> listarPorCuenta(
      @PathVariable String numeroCuenta, @PageableDefault(size = 10) Pageable pageable) {
    return ResponseEntity.ok(movementsUseCase.porCuenta(numeroCuenta, pageable).map(this::toDto));
  }

  @GetMapping("/reportes/cliente/{clienteId}")
  @Operation(
      summary = "Listado de movimientos por cliente y fechas (caso de uso 5)",
      description = "Filtra por cliente y rango de fechas; ordenado por fecha")
  public ResponseEntity<List<ListadoMovementResponse>> listarPorCliente(
      @PathVariable Long clienteId,
      @Parameter(description = "Fecha inicial (ISO, ej. 2026-01-01)")
          @RequestParam(required = false)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate fechaInicio,
      @Parameter(description = "Fecha final (ISO, ej. 2026-12-31)")
          @RequestParam(required = false)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate fechaFin) {
    var filas =
        movementsUseCase.listarPorCliente(
            clienteId,
            fechaInicio != null ? fechaInicio.atStartOfDay() : null,
            fechaFin != null ? fechaFin.atTime(23, 59, 59) : null);
    return ResponseEntity.ok(filas.stream().map(this::toListadoDto).toList());
  }

  @PutMapping("/{id}")
  @Operation(summary = "Editar movimiento", description = "Cambia tipo y/o valor; recalcula el saldo de la cuenta")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Movimiento editado"),
    @ApiResponse(responseCode = "400", description = "Valor invalido o cuenta inactiva"),
    @ApiResponse(responseCode = "404", description = "Movimiento no existe"),
    @ApiResponse(responseCode = "409", description = "Saldo no disponible")
  })
  public ResponseEntity<MovementResponse> editar(
      @PathVariable Long id, @Valid @RequestBody UpdateMovementRequest request) {
    MovementUpdateRequestModel model = new MovementUpdateRequestModel(request.tipoMovimiento(), request.valor());
    return ResponseEntity.ok(toDto(movementsUseCase.editar(id, model)));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Eliminar movimiento", description = "Elimina el registro y revierte su efecto sobre el saldo")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Movimiento eliminado"),
    @ApiResponse(responseCode = "404", description = "Movimiento no existe"),
    @ApiResponse(responseCode = "400", description = "La eliminacion dejaria el saldo negativo")
  })
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    movementsUseCase.eliminar(id);
    return ResponseEntity.noContent().build();
  }

  /** Response Model -> DTO HTTP. */
  private MovementResponse toDto(MovementResponseModel model) {
    var cuenta = model.cuenta();
    return new MovementResponse(
        model.movimientoId(),
        cuenta != null ? toCuentaDto(cuenta) : null,
        model.fecha(),
        model.tipoMovimiento(),
        model.valor(),
        model.saldo());
  }

  /** Response Model de cuenta -> DTO HTTP (con cliente anidado). */
  private AccountResponse toCuentaDto(AccountResponseModel model) {
    var cliente = model.cliente();
    return new AccountResponse(
        model.numeroCuenta(),
        cliente != null
            ? new ClientResponse(
                cliente.clienteId(), cliente.nombre(), cliente.direccion(), cliente.telefono(), cliente.estado())
            : null,
        model.tipoCuenta(),
        model.saldoInicial(),
        model.saldoDisponible(),
        model.estado());
  }

  private ListadoMovementResponse toListadoDto(MovementListItemModel f) {
    return new ListadoMovementResponse(
        f.fecha(),
        f.cliente(),
        f.numeroCuenta(),
        f.tipo(),
        f.saldoInicial(),
        f.estado(),
        f.movimiento(),
        f.saldoDisponible());
  }

  /**
   * DTO HTTP del listado de movimientos por cliente y fechas (caso de uso
   * 5), con el formato del enunciado.
   */
  public record ListadoMovementResponse(
      LocalDate fecha,
      String cliente,
      String numeroCuenta,
      String tipo,
      java.math.BigDecimal saldoInicial,
      Boolean estado,
      java.math.BigDecimal movimiento,
      java.math.BigDecimal saldoDisponible) {}
}
