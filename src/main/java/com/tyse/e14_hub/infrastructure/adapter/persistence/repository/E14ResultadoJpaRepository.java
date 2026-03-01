package com.tyse.e14_hub.infrastructure.adapter.persistence.repository;

import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.E14ResultadoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface E14ResultadoJpaRepository extends JpaRepository<E14ResultadoJpaEntity, Long> {

    boolean existsByE14Name(String e14Name);

    boolean existsByMesaId(Long mesaId);
}
