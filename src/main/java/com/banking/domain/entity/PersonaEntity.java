package com.banking.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad raiz de la herencia Persona -&gt; Cliente con estrategia JOINED:
 * genera una tabla persona y una tabla cliente con PK propia (cliente_id
 * referencia persona_id). No confundir personaId con identificacion.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Entity
@Table(name = "persona")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
public abstract class PersonaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "persona_id")
  private Long personaId;

  @NotBlank
  @Column(name = "nombre", nullable = false, length = 120)
  private String nombre;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "genero", nullable = false, length = 20)
  private Genero genero;

  @NotNull
  @Positive
  @Column(name = "edad", nullable = false)
  private Integer edad;

  @NotBlank
  @Column(name = "identificacion", nullable = false, unique = true, length = 40)
  private String identificacion;

  @NotBlank
  @Column(name = "direccion", nullable = false, length = 200)
  private String direccion;

  @NotBlank
  @Column(name = "telefono", nullable = false, length = 30)
  private String telefono;
}
