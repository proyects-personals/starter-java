package com.banking.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Saldo de una cuenta: tabla relacionada con cuenta mediante la FK
 * numero_cuenta (relacion 1:1) y PK propia saldo_id. Concentra
 * saldo_inicial (historico de apertura) y saldo_actual (vigente,
 * actualizado con cada movimiento). Cada registro, edicion o eliminacion
 * de movimiento actualiza esta fila, de modo que el cambio de saldo queda
 * registrado en su propia tabla relacionada.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Entity
@Table(
    name = "saldo",
    indexes = @Index(name = "idx_saldo_cuenta", columnList = "numero_cuenta"))
@Getter
@Setter
@NoArgsConstructor
public class SaldoEntity {

  /** PK propia de la tabla saldo. */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "saldo_id")
  private Long saldoId;

  /** Cuenta propietaria del saldo (FK numero_cuenta, relacion 1:1). */
  @NotNull
  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "numero_cuenta",
      nullable = false,
      unique = true,
      foreignKey = @ForeignKey(name = "fk_saldo_cuenta"))
  private CuentaEntity cuenta;

  /** Saldo de apertura de la cuenta (historico, no cambia). */
  @NotNull
  @Column(name = "saldo_inicial", nullable = false, precision = 14, scale = 2)
  private BigDecimal saldoInicial;

  /** Saldo vigente; se actualiza con cada movimiento de la cuenta. */
  @NotNull
  @Column(name = "saldo_actual", nullable = false, precision = 14, scale = 2)
  private BigDecimal saldoActual;

  /** Saldo total de creditos (depositos) acumulados de la cuenta. */
  @NotNull
  @Column(name = "total_creditos", nullable = false, precision = 14, scale = 2)
  private BigDecimal totalCreditos = BigDecimal.ZERO;

  /** Saldo total de debitos (retiros) acumulados de la cuenta. */
  @NotNull
  @Column(name = "total_debitos", nullable = false, precision = 14, scale = 2)
  private BigDecimal totalDebitos = BigDecimal.ZERO;
}
