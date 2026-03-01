package com.tyse.e14_hub.application.service;

import com.tyse.e14_hub.application.port.output.PasswordHasherPort;
import com.tyse.e14_hub.application.port.output.TokenGeneratorPort;
import com.tyse.e14_hub.application.port.output.UsuarioPersistencePort;
import com.tyse.e14_hub.application.port.output.UsuarioReadPort;
import com.tyse.e14_hub.domain.exception.AuthenticationFailedException;
import com.tyse.e14_hub.domain.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UsuarioReadPort readPort;
    @Mock private UsuarioPersistencePort persistencePort;
    @Mock private PasswordHasherPort passwordHasher;
    @Mock private TokenGeneratorPort tokenGenerator;

    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(readPort, persistencePort, passwordHasher, tokenGenerator);
    }

    // ========== Login ==========

    @Test
    void loginExitosoRetornaToken() {
        var usuario = new Usuario(1L, "admin", "hashed", "Admin", "ADMIN", true);
        when(readPort.findByUsername("admin")).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("secret123", "hashed")).thenReturn(true);
        when(tokenGenerator.generateToken("admin", "ADMIN")).thenReturn("jwt.token");

        String token = service.login("admin", "secret123");

        assertEquals("jwt.token", token);
        verify(tokenGenerator).generateToken("admin", "ADMIN");
    }

    @Test
    void loginUsuarioNoExisteLanzaExcepcion() {
        when(readPort.findByUsername("noexiste")).thenReturn(Optional.empty());

        assertThrows(AuthenticationFailedException.class,
                () -> service.login("noexiste", "pass"));

        verify(tokenGenerator, never()).generateToken(any(), any());
    }

    @Test
    void loginPasswordIncorrectoLanzaExcepcion() {
        var usuario = new Usuario(1L, "admin", "hashed", "Admin", "ADMIN", true);
        when(readPort.findByUsername("admin")).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("wrong", "hashed")).thenReturn(false);

        assertThrows(AuthenticationFailedException.class,
                () -> service.login("admin", "wrong"));

        verify(tokenGenerator, never()).generateToken(any(), any());
    }

    @Test
    void loginUsuarioInactivoLanzaExcepcion() {
        var usuario = new Usuario(1L, "admin", "hashed", "Admin", "ADMIN", false);
        when(readPort.findByUsername("admin")).thenReturn(Optional.of(usuario));

        assertThrows(AuthenticationFailedException.class,
                () -> service.login("admin", "secret123"));

        verify(passwordHasher, never()).matches(any(), any());
    }

    @Test
    void loginMensajeNoRevelaSiEsUserOPassword() {
        when(readPort.findByUsername("noexiste")).thenReturn(Optional.empty());

        var ex = assertThrows(AuthenticationFailedException.class,
                () -> service.login("noexiste", "pass"));

        assertEquals("Credenciales invalidas", ex.getMessage());
    }

    // ========== Register ==========

    @Test
    void registerExitosoRetornaUsuario() {
        when(persistencePort.existsByUsername("nuevo")).thenReturn(false);
        when(passwordHasher.hash("pass123")).thenReturn("hashed_pass");
        var saved = new Usuario(1L, "nuevo", "hashed_pass", "Nuevo User", "VIEWER", true);
        when(persistencePort.save("nuevo", "hashed_pass", "Nuevo User", "VIEWER")).thenReturn(saved);

        var result = service.register("nuevo", "pass123", "Nuevo User", "VIEWER");

        assertEquals("nuevo", result.username());
        assertEquals("VIEWER", result.rol());
        verify(persistencePort).save("nuevo", "hashed_pass", "Nuevo User", "VIEWER");
    }

    @Test
    void registerDuplicadoLanzaExcepcion() {
        when(persistencePort.existsByUsername("admin")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.register("admin", "pass", "Admin", "ADMIN"));

        verify(persistencePort, never()).save(any(), any(), any(), any());
    }
}
