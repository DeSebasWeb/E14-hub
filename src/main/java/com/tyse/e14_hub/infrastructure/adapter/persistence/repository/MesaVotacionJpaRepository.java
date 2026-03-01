package com.tyse.e14_hub.infrastructure.adapter.persistence.repository;

import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.MesaVotacionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MesaVotacionJpaRepository extends JpaRepository<MesaVotacionJpaEntity, Long> {

    Optional<MesaVotacionJpaEntity> findByPuestoIdAndNumeroMesa(int puestoId, int numeroMesa);
}
