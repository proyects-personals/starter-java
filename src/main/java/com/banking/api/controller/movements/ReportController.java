package com.banking.api.controller.movements;

import com.banking.application.use_cases.movements.MovementsUseCase;
import com.banking.domain.dto.account.AccountResponse;
import com.banking.domain.dto.client.ClientResponse;
import com.banking.domain.dto.movements.MovementResponse;
import com.banking.domain.models.account.AccountResponseModel;
import com.banking.domain.models.movements.MovementReportModel;
import com.banking.domain.models.movements.MovementResponseModel;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de reportes (estado de cuenta): JSON, PDF descargable y PDF en
 * base64. El controlador solo ejecuta el caso de uso y arma la respuesta
 * HTTP; sin logica de negocio y sin acceso a infrastructure.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/reportes")
@Tag(name = "Reportes", description = "Estado de cuenta por cliente y rango de fechas (JSON y PDF)")
public class ReportController {

  private final MovementsUseCase movementsUseCase;

  public ReportController(MovementsUseCase movementsUseCase) {
    this.movementsUseCase = movementsUseCase;
  }

  @GetMapping
  @Operation(
      summary = "Estado de cuenta (JSON)",
      description = "Cuentas del cliente con saldos, movimientos del periodo y totales de creditos/debitos")
  @ApiResponse(responseCode = "200", description = "Reporte generado")
  public ResponseEntity<ReportApiResponse> estadoCuenta(
      @Parameter(description = "Id del cliente", required = true) @RequestParam Long clienteId,
      @Parameter(description = "Fecha inicial (ISO, ej. 2026-01-01T00:00:00)")
          @RequestParam(required = false)
          LocalDateTime fechaInicio,
      @Parameter(description = "Fecha final (ISO, ej. 2026-12-31T23:59:59)")
          @RequestParam(required = false)
          LocalDateTime fechaFin) {
    MovementReportModel reporte = movementsUseCase.reporte(clienteId, fechaInicio, fechaFin);
    return ResponseEntity.ok(toDto(reporte));
  }

  @GetMapping("/pdf")
  @Operation(summary = "Estado de cuenta (PDF descargable)", description = "Descarga el reporte en formato PDF")
  @ApiResponse(responseCode = "200", description = "PDF generado")
  public ResponseEntity<byte[]> estadoCuentaPdf(
      @Parameter(description = "Id del cliente", required = true) @RequestParam Long clienteId,
      @Parameter(description = "Fecha inicial (ISO)") @RequestParam(required = false) LocalDateTime fechaInicio,
      @Parameter(description = "Fecha final (ISO)") @RequestParam(required = false) LocalDateTime fechaFin) {
    byte[] pdf = movementsUseCase.reportePdf(clienteId, fechaInicio, fechaFin);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_PDF);
    headers.setContentDisposition(
        ContentDisposition.attachment().filename("estado-cuenta-" + clienteId + ".pdf").build());
    return ResponseEntity.ok().headers(headers).body(pdf);
  }

  @GetMapping("/pdf-base64")
  @Operation(
      summary = "Estado de cuenta (PDF en base64)",
      description = "Devuelve el PDF codificado en base64 dentro de un JSON")
  @ApiResponse(responseCode = "200", description = "PDF base64 generado")
  public ResponseEntity<PdfBase64Response> estadoCuentaPdfBase64(
      @Parameter(description = "Id del cliente", required = true) @RequestParam Long clienteId,
      @Parameter(description = "Fecha inicial (ISO)") @RequestParam(required = false) LocalDateTime fechaInicio,
      @Parameter(description = "Fecha final (ISO)") @RequestParam(required = false) LocalDateTime fechaFin) {
    byte[] pdf = movementsUseCase.reportePdf(clienteId, fechaInicio, fechaFin);
    String base64 = Base64.getEncoder().encodeToString(pdf);
    return ResponseEntity.ok(new PdfBase64Response("estado-cuenta-" + clienteId + ".pdf", base64));
  }

  /** Response Model -> DTO HTTP. */
  private ReportApiResponse toDto(MovementReportModel reporte) {
    List<MovementResponse> movimientos = reporte.movimientos().stream().map(this::toMovementDto).toList();
    return new ReportApiResponse(
        reporte.clienteId(),
        reporte.nombreCliente(),
        reporte.fechaInicio(),
        reporte.fechaFin(),
        reporte.cuentas().stream()
            .map(
                c ->
                    new ReportApiResponse.CuentaApi(
                        c.numeroCuenta(), c.tipoCuenta(), c.saldoInicial(), c.saldoDisponible(), c.estado()))
            .toList(),
        movimientos,
        reporte.totalCreditos(),
        reporte.totalDebitos(),
        reporte.saldoTotal());
  }

  private MovementResponse toMovementDto(MovementResponseModel model) {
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

  /**
   * DTO HTTP del estado de cuenta.
   */
  public record ReportApiResponse(
      Long clienteId,
      String nombreCliente,
      LocalDateTime fechaInicio,
      LocalDateTime fechaFin,
      List<CuentaApi> cuentas,
      List<MovementResponse> movimientos,
      BigDecimal totalCreditos,
      BigDecimal totalDebitos,
      BigDecimal saldoTotal) {

    /**
     * Cuenta resumida dentro del reporte HTTP.
     */
    public record CuentaApi(
        String numeroCuenta,
        String tipoCuenta,
        BigDecimal saldoInicial,
        BigDecimal saldoDisponible,
        Boolean estado) {}
  }

  /**
   * DTO HTTP del PDF en base64.
   */
  public record PdfBase64Response(String nombreArchivo, String pdfBase64) {}
}
