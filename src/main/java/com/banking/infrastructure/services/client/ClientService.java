package com.banking.infrastructure.services.client;

import com.banking.domain.entity.ClienteEntity;
import com.banking.infrastructure.persistence.ClienteJpaRepository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio concreto de persistencia de clientes con Spring Data JPA. Solo
 * ejecuta operaciones tecnicas: consultas, inserciones, actualizaciones y
 * el cifrado BCrypt de la contrasena; sin reglas de negocio.
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
@Service
@Transactional
public class ClientService extends ClientServiceAbstract {

  private final ClienteJpaRepository jpa;
  private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public ClientService(ClienteJpaRepository jpa) {
    this.jpa = jpa;
  }

  @Override
  public ClienteEntity guardar(ClienteEntity cliente, String contrasenaPlana) {
    ClienteEntity entity =
        cliente.getPersonaId() == null ? new ClienteEntity() : jpa.findById(cliente.getPersonaId()).orElseThrow();
    entity.setNombre(cliente.getNombre());
    entity.setGenero(cliente.getGenero());
    entity.setEdad(cliente.getEdad());
    entity.setIdentificacion(cliente.getIdentificacion());
    entity.setDireccion(cliente.getDireccion());
    entity.setTelefono(cliente.getTelefono());
    entity.setEstado(cliente.getEstado());
    if (contrasenaPlana != null) {
      entity.setContrasena(passwordEncoder.encode(contrasenaPlana));
    }
    return jpa.save(entity);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<ClienteEntity> buscarPorId(Long clienteId) {
    return jpa.findById(clienteId);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<ClienteEntity> listar(Pageable pageable, boolean soloActivos) {
    Page<ClienteEntity> page = soloActivos ? jpa.findByEstadoTrue(pageable) : jpa.findAll(pageable);
    return page;
  }
}
