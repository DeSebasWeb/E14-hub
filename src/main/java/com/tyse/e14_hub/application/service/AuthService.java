package com.tyse.e14_hub.application.service;

import com.tyse.e14_hub.application.port.input.LoginUseCase;
import com.tyse.e14_hub.application.port.input.RegisterUsuarioUseCase;
import com.tyse.e14_hub.application.port.output.PasswordHasherPort;
import com.tyse.e14_hub.application.port.output.TokenGeneratorPort;
import com.tyse.e14_hub.application.port.output.UsuarioPersistencePort;
import com.tyse.e14_hub.application.port.output.UsuarioReadPort;
import com.tyse.e14_hub.domain.exception.AuthenticationFailedException;
import com.tyse.e14_hub.domain.model.Usuario;

import java.util.logging.Logger;

public class AuthService implements LoginUseCase, RegisterUsuarioUseCase {

    private static final Logger logger = Logger.getLogger(AuthService.class.getName());

    private final UsuarioReadPort usuarioRead;
    private final UsuarioPersistencePort usuarioPersistence;
    private final PasswordHasherPort passwordHasher;
    private final TokenGeneratorPort tokenGenerator;

    public AuthService(UsuarioReadPort usuarioRead,
                       UsuarioPersistencePort usuarioPersistence,
                       PasswordHasherPort passwordHasher,
                       TokenGeneratorPort tokenGenerator) {
        this.usuarioRead = usuarioRead;
        this.usuarioPersistence = usuarioPersistence;
        this.passwordHasher = passwordHasher;
        this.tokenGenerator = tokenGenerator;
    }

    @Override
    public String login(String username, String rawPassword) {
        var usuario = usuarioRead.findByUsername(username)
                .orElseThrow(() -> new AuthenticationFailedException("Credenciales invalidas"));

        if (!usuario.activo()) {
            throw new AuthenticationFailedException("Usuario desactivado");
        }

        if (!passwordHasher.matches(rawPassword, usuario.passwordHash())) {
            throw new AuthenticationFailedException("Credenciales invalidas");
        }

        logger.info(() -> "Login exitoso: " + username);
        return tokenGenerator.generateToken(usuario.username(), usuario.rol());
    }

    @Override
    public Usuario register(String username, String rawPassword, String nombreCompleto, String rol) {
        if (usuarioPersistence.existsByUsername(username)) {
            throw new IllegalArgumentException("El username '" + username + "' ya existe");
        }

        String hash = passwordHasher.hash(rawPassword);
        var usuario = usuarioPersistence.save(username, hash, nombreCompleto, rol);
        logger.info(() -> "Usuario registrado: " + username + " [rol=" + rol + "]");
        return usuario;
    }
}
