package com.tyse.e14_hub.infrastructure.adapter.persistence.repository;

import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.DivipolJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DivipolJpaRepository extends JpaRepository<DivipolJpaEntity, Integer> {

    Optional<DivipolJpaEntity> findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(
            int codDepto, int codMipio, int codZona, String codPuesto);
}
