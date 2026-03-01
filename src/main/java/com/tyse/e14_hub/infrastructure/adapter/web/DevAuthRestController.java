package com.tyse.e14_hub.infrastructure.adapter.web;

import com.tyse.e14_hub.application.port.input.RegisterUsuarioUseCase;
import com.tyse.e14_hub.domain.model.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@ConditionalOnProperty(name = "app.auth.register-enabled", havingValue = "true")
@Tag(name = "Autenticación (Dev)", description = "Registro de usuarios — solo disponible cuando AUTH_REGISTER_ENABLED=true")
public class DevAuthRestController {

    private final RegisterUsuarioUseCase registerUseCase;

    public DevAuthRestController(RegisterUsuarioUseCase registerUseCase) {
        this.registerUseCase = registerUseCase;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar usuario (solo desarrollo)",
            description = "Crea un nuevo usuario con username, password, nombre completo y rol. "
                    + "Este endpoint solo está activo cuando AUTH_REGISTER_ENABLED=true.")
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        Usuario usuario = registerUseCase.register(
                request.username(), request.password(),
                request.nombreCompleto(), request.rol());
        return new RegisterResponse(usuario.id(), usuario.username(),
                usuario.nombreCompleto(), usuario.rol());
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 50) String username,
            @NotBlank @Size(min = 6) String password,
            @NotBlank @Size(max = 200) String nombreCompleto,
            @NotBlank @Size(max = 30) String rol
    ) {}

    public record RegisterResponse(Long id, String username, String nombreCompleto, String rol) {}
}
