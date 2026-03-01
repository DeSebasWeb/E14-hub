package com.tyse.e14_hub.infrastructure.adapter.persistence.repository;

import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.E14NoResueltoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface E14NoResueltoJpaRepository extends JpaRepository<E14NoResueltoJpaEntity, Long> {
    boolean existsByE14Name(String e14Name);
}
