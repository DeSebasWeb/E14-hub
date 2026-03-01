package com.tyse.e14_hub.application.port.output;

import com.tyse.e14_hub.domain.model.Usuario;

public interface UsuarioPersistencePort {

    Usuario save(String username, String passwordHash, String nombreCompleto, String rol);

    boolean existsByUsername(String username);
}
