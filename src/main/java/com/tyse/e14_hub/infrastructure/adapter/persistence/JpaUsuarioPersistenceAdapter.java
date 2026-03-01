package com.tyse.e14_hub.infrastructure.adapter.persistence;

import com.tyse.e14_hub.application.port.output.UsuarioPersistencePort;
import com.tyse.e14_hub.application.port.output.UsuarioReadPort;
import com.tyse.e14_hub.domain.model.Usuario;
import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.UsuarioJpaEntity;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.UsuarioJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class JpaUsuarioPersistenceAdapter implements UsuarioReadPort, UsuarioPersistencePort {

    private final UsuarioJpaRepository repository;

    public JpaUsuarioPersistenceAdapter(UsuarioJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        return repository.findByUsername(username).map(this::toDomain);
    }

    @Override
    public Usuario save(String username, String passwordHash, String nombreCompleto, String rol) {
        var entity = new UsuarioJpaEntity();
        entity.setUsername(username);
        entity.setPasswordHash(passwordHash);
        entity.setNombreCompleto(nombreCompleto);
        entity.setRol(rol);

        var now = LocalDateTime.now();
        entity.setCreatedDate(now);
        entity.setLastModifiedDate(now);

        return toDomain(repository.save(entity));
    }

    @Override
    public boolean existsByUsername(String username) {
        return repository.existsByUsername(username);
    }

    private Usuario toDomain(UsuarioJpaEntity entity) {
        return new Usuario(
                entity.getId(),
                entity.getUsername(),
                entity.getPasswordHash(),
                entity.getNombreCompleto(),
                entity.getRol(),
                entity.isActivo()
        );
    }
}
