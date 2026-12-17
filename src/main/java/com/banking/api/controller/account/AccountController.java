package com.banking.api.controller.account;

import com.banking.application.use_cases.account.AccountUseCase;
import com.banking.domain.dto.account.AccountResponse;
import com.banking.domain.dto.account.CreateAccountRequest;
import com.banking.domain.dto.account.UpdateAccountRequest;
import com.banking.domain.dto.client.ClientResponse;
import com.banking.domain.models.account.AccountRequestModel;
import com.banking.domain.models.account.AccountResponseModel;
import com.banking.domain.models.account.AccountUpdateRequestModel;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import java.net.URI;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST de cuentas. Recibe las peticiones HTTP, transforma los
 * DTOs HTTP en Request Models y ejecuta el caso de uso correspondiente; sin
 * logica de negocio y sin acceso a repositorios ni servicios de
 * infraestructura.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/cuentas")
@Tag(name = "Cuentas", description = "Administracion de cuentas bancarias")
public class AccountController {

  private final AccountUseCase accountUseCase;

  public AccountController(AccountUseCase accountUseCase) {
    this.accountUseCase = accountUseCase;
  }

  @PostMapping
  @Operation(
      summary = "Crear cuenta",
      description =
          "Genera un numero de cuenta unico de 10 digitos. El saldoInicial queda registrado en la "
              + "tabla saldo como saldo_inicial y saldo_actual (saldoDisponible = saldoInicial al "
              + "crear). La respuesta incluye el cliente anidado como objeto.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Cuenta creada"),
    @ApiResponse(responseCode = "400", description = "Datos invalidos"),
    @ApiResponse(responseCode = "404", description = "Cliente no existe"),
    @ApiResponse(responseCode = "409", description = "Cliente inactivo")
  })
  public ResponseEntity<AccountResponse> crear(@Valid @RequestBody CreateAccountRequest request) {
    // DTO HTTP -> Request Model -> Use Case.
    AccountRequestModel model =
        new AccountRequestModel(request.clienteId(), request.tipoCuenta(), request.saldoInicial(), null);
    AccountResponseModel result = accountUseCase.crear(model);
    return ResponseEntity.created(URI.create("/api/v1/cuentas/" + result.numeroCuenta())).body(toDto(result));
  }

  @GetMapping
  @Operation(summary = "Listar cuentas")
  public ResponseEntity<Page<AccountResponse>> listar(@PageableDefault(size = 10) Pageable pageable) {
    return ResponseEntity.ok(accountUseCase.listar(pageable).map(this::toDto));
  }

  @GetMapping("/{numeroCuenta}")
  @Operation(summary = "Obtener cuenta por numero")
  public ResponseEntity<AccountResponse> obtener(@PathVariable String numeroCuenta) {
    return ResponseEntity.ok(toDto(accountUseCase.porNumero(numeroCuenta)));
  }

  @GetMapping("/cliente/{clienteId}")
  @Operation(summary = "Cuentas de un cliente")
  public ResponseEntity<Page<AccountResponse>> listarPorCliente(
      @PathVariable Long clienteId, @PageableDefault(size = 10) Pageable pageable) {
    return ResponseEntity.ok(accountUseCase.porCliente(clienteId, pageable).map(this::toDto));
  }

  @PutMapping("/{numeroCuenta}")
  @Operation(summary = "Actualizar cuenta", description = "Tipo y/o estado; el saldo solo cambia por movimientos")
  public ResponseEntity<AccountResponse> actualizar(
      @PathVariable String numeroCuenta, @Valid @RequestBody UpdateAccountRequest request) {
    AccountUpdateRequestModel model = new AccountUpdateRequestModel(request.tipoCuenta(), request.estado());
    return ResponseEntity.ok(toDto(accountUseCase.actualizar(numeroCuenta, model)));
  }

  @PatchMapping("/{numeroCuenta}/estado")
  @Operation(summary = "Cambiar estado de la cuenta")
  public ResponseEntity<AccountResponse> cambiarEstado(
      @PathVariable String numeroCuenta, @RequestBody Map<String, Boolean> body) {
    Boolean estado = body.get("estado");
    if (estado == null) {
      return ResponseEntity.badRequest().build();
    }
    return ResponseEntity.ok(toDto(accountUseCase.cambiarEstado(numeroCuenta, estado)));
  }

  @DeleteMapping("/{numeroCuenta}")
  @Operation(summary = "Eliminar cuenta (logico)")
  public ResponseEntity<Void> eliminar(@PathVariable String numeroCuenta) {
    accountUseCase.cambiarEstado(numeroCuenta, false);
    return ResponseEntity.noContent().build();
  }

  /** Response Model -> DTO HTTP. */
  private AccountResponse toDto(AccountResponseModel model) {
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
}
