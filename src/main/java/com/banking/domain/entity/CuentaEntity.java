package com.banking.domain.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad de cuenta bancaria. PK numero_cuenta; FK cliente_id hacia cliente
 * y FK saldo_id hacia la tabla saldo, donde viven saldo_inicial y
 * saldo_actual (actualizado con cada movimiento).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Entity
@Table(
    name = "cuenta",
    indexes = {
      @Index(name = "idx_cuenta_cliente", columnList = "cliente_id"),
      @Index(name = "idx_cuenta_estado", columnList = "estado")
    })
@Getter
@Setter
@NoArgsConstructor
public class CuentaEntity {

  @Id
  @Column(name = "numero_cuenta", length = 20)
  private String numeroCuenta;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_cuenta", nullable = false, length = 20)
  private TipoCuenta tipoCuenta;

  @NotNull
  @Column(name = "saldo_inicial", nullable = false, precision = 14, scale = 2)
  private BigDecimal saldoInicial;

  /** Saldo vigente de la cuenta; se actualiza con cada movimiento. */
  @NotNull
  @Column(name = "saldo_actual", nullable = false, precision = 14, scale = 2)
  private BigDecimal saldoActual = BigDecimal.ZERO;

  /** Saldo de la cuenta (tabla relacionada saldo: inicial y actual). */
  @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  @JoinColumn(
      name = "saldo_id",
      unique = true,
      foreignKey = @ForeignKey(name = "fk_cuenta_saldo"))
  private SaldoEntity saldo;

  @NotNull
  @Column(name = "estado", nullable = false)
  private Boolean estado = Boolean.TRUE;

  @NotNull
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "cliente_id", nullable = false, foreignKey = @ForeignKey(name = "fk_cuenta_cliente"))
  private ClienteEntity cliente;
}
