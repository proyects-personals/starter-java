package com.banking.application.mappers.client;

import com.banking.domain.entity.ClienteEntity;
import com.banking.domain.entity.Genero;
import com.banking.domain.models.client.ClientRequestModel;
import com.banking.domain.models.client.ClientResponseModel;
import com.banking.domain.models.client.ClientUpdateRequestModel;

import org.springframework.stereotype.Component;

/**
 * Mapper del modulo client: transforma Request Models en ClientEntity y
 * ClientEntity en Response Models. Normaliza los datos de texto a
 * mayusculas para consistencia de la informacion. No contiene logica de
 * negocio ni accede a la base de datos.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Component
public class ClientMapper {

  /** Normaliza un texto a mayusculas (null-safe). */
  private String aMayusculas(String valor) {
    return valor != null ? valor.toUpperCase() : null;
  }

  /** Convierte el Request Model de creacion en una entidad nueva (sin id). */
  public ClienteEntity toEntity(ClientRequestModel request) {
    ClienteEntity entity = new ClienteEntity();
    entity.setNombre(aMayusculas(request.nombre()));
    entity.setGenero(Genero.OTRO);
    entity.setEdad(1);
    entity.setIdentificacion(
        request.nombre().toUpperCase().replace(' ', '-') + "-" + System.currentTimeMillis() % 100000);
    entity.setDireccion(aMayusculas(request.direccion()));
    entity.setTelefono(aMayusculas(request.telefono()));
    entity.setEstado(request.estado() == null || request.estado());
    return entity;
  }
  /** Aplica los datos de actualizacion sobre una entidad existente. */
  public void updateEntity(ClienteEntity entity, ClientUpdateRequestModel request) {
    entity.setNombre(aMayusculas(request.nombre()));
    entity.setDireccion(aMayusculas(request.direccion()));
    entity.setTelefono(aMayusculas(request.telefono()));
  }

  /** Convierte la entidad persistida en el Response Model. */
  public ClientResponseModel toResponseModel(ClienteEntity entity) {
    return new ClientResponseModel(
        entity.getPersonaId(),
        entity.getNombre(),
        entity.getDireccion(),
        entity.getTelefono(),
        entity.getEstado());
  }
}
