package com.banking.infrastructure.persistence;

import com.banking.domain.entity.ClienteEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Repositorio JPA de clientes (detalle de infraestructura).
 *
 * @author Steveen Cues
 * @version 1.0.0
 */
public interface ClienteJpaRepository
    extends JpaRepository<ClienteEntity, Long>, JpaSpecificationExecutor<ClienteEntity> {

  Page<ClienteEntity> findByEstadoTrue(Pageable pageable);
}
