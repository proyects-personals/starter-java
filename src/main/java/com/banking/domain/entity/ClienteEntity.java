package com.banking.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cliente: hereda de Persona (JOINED) con su propia PK cliente_id que
 * referencia persona_id, y agrega contrasena y estado. Un cliente puede
 * tener una o muchas cuentas (relacion 1:N con cuenta via FK cliente_id).
 * Sin rol: no esta en los requerimientos.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Entity
@Table(name = "cliente", indexes = @Index(name = "idx_cliente_estado", columnList = "estado"))
@PrimaryKeyJoinColumn(name = "cliente_id", foreignKey = @ForeignKey(name = "fk_cliente_persona"))
@Getter
@Setter
@NoArgsConstructor
public class ClienteEntity extends PersonaEntity {

  @NotBlank
  @Size(min = 60, max = 100)
  @Column(name = "contrasena", nullable = false, length = 100)
  private String contrasena;

  @NotNull
  @Column(name = "estado", nullable = false)
  private Boolean estado = Boolean.TRUE;

  /** Cuentas del cliente (relacion 1:N via FK cuenta.cliente_id). */
  @OneToMany(mappedBy = "cliente", fetch = FetchType.LAZY)
  private List<CuentaEntity> cuentas = new ArrayList<>();
}
