package com.banking.infrastructure.report;

import com.banking.domain.constants.Formatos;
import com.banking.domain.models.movements.MovementReportModel;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

/**
 * Generador de reportes PDF con OpenPDF. Recibe el estado de cuenta ya
 * calculado por el caso de uso y solo lo renderiza (separacion de
 * responsabilidades).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Component
public class ReportePdfGenerator {

  private static final Font TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
  private static final Font HEADER = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
  private static final Font BODY = FontFactory.getFont(FontFactory.HELVETICA, 9);
  private static final Color HEADER_BG = new Color(31, 78, 121);
  private static final DateTimeFormatter FMT = Formatos.FECHA_HORA_REPORTE;

  /**
   * Genera el PDF del estado de cuenta del cliente.
   *
   * @param reporte reporte calculado con cuentas, movimientos y totales
   * @return bytes del PDF
   */
  public byte[] generar(MovementReportModel reporte) {
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Document document = new Document(PageSize.A4);
      PdfWriter.getInstance(document, out);
      document.open();

      document.add(new Paragraph("Estado de Cuenta", TITLE));
      document.add(
          new Paragraph("Cliente: " + safe(reporte.nombreCliente()) + " (id " + reporte.clienteId() + ")", BODY));
      document.add(new Paragraph(
          "Periodo: " + reporte.fechaInicio().format(FMT) + " - " + reporte.fechaFin().format(FMT), BODY));
      document.add(new Paragraph("Generado: " + LocalDateTime.now().format(FMT), BODY));
      document.add(spacer());

      document.add(new Paragraph("Cuentas asociadas", BODY));
      PdfPTable cuentasTable = new PdfPTable(new float[] {2f, 1.5f, 1.5f, 1.5f, 1f});
      cuentasTable.setWidthPercentage(100);
      addHeader(cuentasTable, "Numero", "Tipo", "Saldo inicial", "Saldo disponible", "Estado");
      for (var c : reporte.cuentas()) {
        addRow(
            cuentasTable,
            safe(c.numeroCuenta()),
            safe(c.tipoCuenta()),
            c.saldoInicial() != null ? c.saldoInicial().toPlainString() : "-",
            c.saldoDisponible() != null ? c.saldoDisponible().toPlainString() : "-",
            Boolean.TRUE.equals(c.estado()) ? "Activa" : "Inactiva");
      }
      document.add(cuentasTable);
      document.add(spacer());

      document.add(new Paragraph("Movimientos del periodo", BODY));
      PdfPTable table = new PdfPTable(new float[] {2f, 2.5f, 1.3f, 1.3f, 1.3f});
      table.setWidthPercentage(100);
      addHeader(table, "Fecha", "Numero de cuenta", "Tipo", "Movimiento", "Saldo disponible");
      for (var m : reporte.movimientos()) {
        addRow(
            table,
            m.fecha() != null ? m.fecha().format(FMT) : "-",
            m.cuenta() != null ? safe(m.cuenta().numeroCuenta()) : "-",
            m.tipoMovimiento() != null ? m.tipoMovimiento().name() : "-",
            m.valor() != null ? m.valor().toPlainString() : "-",
            m.saldo() != null ? m.saldo().toPlainString() : "-");
      }
      document.add(table);

      document.add(spacer());
      document.add(new Paragraph("Total creditos: " + reporte.totalCreditos().toPlainString(), BODY));
      document.add(new Paragraph("Total debitos: " + reporte.totalDebitos().toPlainString(), BODY));
      document.add(new Paragraph("Saldo total: " + reporte.saldoTotal().toPlainString(), BODY));

      document.close();
      return out.toByteArray();
    } catch (Exception e) {
      throw new IllegalStateException("Error generando el PDF del reporte", e);
    }
  }
  private void addHeader(PdfPTable table, String... headers) {
    for (String h : headers) {
      PdfPCell cell = new PdfPCell(new Phrase(h, HEADER));
      cell.setBackgroundColor(HEADER_BG);
      table.addCell(cell);
    }
  }

  private void addRow(PdfPTable table, String... values) {
    for (String v : values) {
      table.addCell(new PdfPCell(new Phrase(v, BODY)));
    }
  }

  private Element spacer() {
    Paragraph p = new Paragraph(" ");
    p.setSpacingBefore(8);
    return p;
  }

  private String safe(String value) {
    return value != null ? value : "-";
  }
}
