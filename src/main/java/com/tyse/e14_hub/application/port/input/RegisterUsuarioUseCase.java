package com.tyse.e14_hub.application.port.input;

import com.tyse.e14_hub.domain.model.Usuario;

public interface RegisterUsuarioUseCase {

    Usuario register(String username, String rawPassword, String nombreCompleto, String rol);
}
