package com.banking.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad de movimiento. PK movimiento_id; FK numero_cuenta hacia cuenta y
 * FK saldo_id hacia la fila de saldo vigente al momento de la operacion.
 * El valor lleva signo: credito (deposito) positivo, debito (retiro)
 * negativo. El saldo resultante se deriva de la fila de saldo referenciada
 * (no se almacena en el movimiento).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Entity
@Table(
    name = "movimiento",
    indexes = {
      @Index(name = "idx_movimiento_cuenta", columnList = "numero_cuenta"),
      @Index(name = "idx_movimiento_fecha", columnList = "fecha")
    })
@Getter
@Setter
@NoArgsConstructor
public class MovimientoEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "movimiento_id")
  private Long movimientoId;

  /**
   * Cuenta del movimiento: FK numero_cuenta que referencia la PK de la
   * tabla cuenta. Un movimiento pertenece a una sola cuenta; una cuenta
   * acumula muchos movimientos (relacion 1:N).
   */
  @NotNull
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "numero_cuenta", nullable = false, foreignKey = @ForeignKey(name = "fk_movimiento_cuenta"))
  private CuentaEntity cuenta;

  /** Fila de saldo de la cuenta al momento de la operacion (FK saldo_id). */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "saldo_id", nullable = false, foreignKey = @ForeignKey(name = "fk_movimiento_saldo"))
  private SaldoEntity saldoRef;

  @NotNull
  @Column(name = "fecha", nullable = false)
  private LocalDateTime fecha;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_movimiento", nullable = false, length = 20)
  private TipoMovimiento tipoMovimiento;

  @NotNull
  @Column(name = "valor", nullable = false, precision = 14, scale = 2)
  private BigDecimal valor;

  @PrePersist
  void prePersist() {
    if (fecha == null) {
      fecha = LocalDateTime.now();
    }
  }
}
