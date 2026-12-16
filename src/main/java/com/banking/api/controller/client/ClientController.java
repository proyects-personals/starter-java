package com.banking.api.controller.client;

import com.banking.application.use_cases.client.ClientUseCase;
import com.banking.domain.dto.client.ChangeStatusRequest;
import com.banking.domain.dto.client.ClientResponse;
import com.banking.domain.dto.client.CreateClientRequest;
import com.banking.domain.dto.client.UpdateClientRequest;
import com.banking.domain.models.client.ClientRequestModel;
import com.banking.domain.models.client.ClientResponseModel;
import com.banking.domain.models.client.ClientUpdateRequestModel;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import java.net.URI;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST de clientes. Recibe las peticiones HTTP, valida aspectos
 * del protocolo, transforma los DTOs HTTP en Request Models y ejecuta el
 * caso de uso correspondiente; sin logica de negocio y sin acceso a
 * repositorios ni servicios de infraestructura.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/clientes")
@Tag(name = "Clientes", description = "Administracion de personas y clientes del sistema bancario")
public class ClientController {

  private final ClientUseCase clientUseCase;

  public ClientController(ClientUseCase clientUseCase) {
    this.clientUseCase = clientUseCase;
  }

  @PostMapping
  @Operation(
      summary = "Crear cliente",
      description = "Registra un cliente con nombres, direccion, telefono, contrasena y estado")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Cliente creado"),
    @ApiResponse(responseCode = "400", description = "Datos invalidos")
  })
  public ResponseEntity<ClientResponse> crear(@Valid @RequestBody CreateClientRequest request) {
    // DTO HTTP -> Request Model -> Use Case.
    ClientRequestModel model =
        new ClientRequestModel(
            request.nombre(), request.direccion(), request.telefono(), request.contrasena(), request.estado());
    ClientResponseModel result = clientUseCase.crear(model);
    return ResponseEntity.created(URI.create("/api/v1/clientes/" + result.clienteId())).body(toDto(result));
  }

  @PostMapping("/register")
  @Operation(
      summary = "Registro publico de cliente",
      description = "Crea un cliente con nombres, direccion, telefono, contrasena y estado")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Cliente creado"),
    @ApiResponse(responseCode = "400", description = "Datos invalidos")
  })
  public ResponseEntity<ClientResponse> register(@Valid @RequestBody CreateClientRequest request) {
    return crear(request);
  }

  @GetMapping
  @Operation(summary = "Listar clientes", description = "Listado paginado con filtro de activos")
  public ResponseEntity<Page<ClientResponse>> listar(
      @PageableDefault(size = 10, sort = "nombre") Pageable pageable,
      @Parameter(description = "Solo clientes activos") @RequestParam(defaultValue = "true") boolean soloActivos) {
    return ResponseEntity.ok(clientUseCase.listar(pageable, soloActivos).map(this::toDto));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Obtener cliente por id")
  public ResponseEntity<ClientResponse> obtener(@PathVariable Long id) {
    return ResponseEntity.ok(toDto(clientUseCase.porId(id)));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Actualizar cliente")
  public ResponseEntity<ClientResponse> actualizar(
      @PathVariable Long id, @Valid @RequestBody UpdateClientRequest request) {
    ClientUpdateRequestModel model =
        new ClientUpdateRequestModel(request.nombre(), request.direccion(), request.telefono());
    return ResponseEntity.ok(toDto(clientUseCase.actualizar(id, model)));
  }

  @PatchMapping("/{id}/estado")
  @Operation(summary = "Cambiar estado del cliente", description = "Activar/desactivar")
  public ResponseEntity<ClientResponse> cambiarEstado(
      @PathVariable Long id, @Valid @RequestBody ChangeStatusRequest request) {
    return ResponseEntity.ok(toDto(clientUseCase.cambiarEstado(id, request.estado())));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Eliminar cliente (logico)", description = "Marca estado=false; nunca borra fisicamente")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    clientUseCase.cambiarEstado(id, false);
    return ResponseEntity.noContent().build();
  }

  /** Response Model -> DTO HTTP. */
  private ClientResponse toDto(ClientResponseModel model) {
    return new ClientResponse(model.clienteId(), model.nombre(), model.direccion(), model.telefono(), model.estado());
  }
}
