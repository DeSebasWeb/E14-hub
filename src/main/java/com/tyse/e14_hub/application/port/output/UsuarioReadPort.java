package com.tyse.e14_hub.application.port.output;

import com.tyse.e14_hub.domain.model.Usuario;

import java.util.Optional;

public interface UsuarioReadPort {

    Optional<Usuario> findByUsername(String username);
}
