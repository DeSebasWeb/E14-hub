package com.tyse.e14_hub.infrastructure.adapter.persistence.repository;

import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.UsuarioJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioJpaEntity, Long> {

    Optional<UsuarioJpaEntity> findByUsername(String username);

    boolean existsByUsername(String username);
}
