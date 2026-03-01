package com.tyse.e14_hub.infrastructure.config;

import com.tyse.e14_hub.application.port.output.PasswordHasherPort;
import com.tyse.e14_hub.application.port.output.TokenGeneratorPort;
import com.tyse.e14_hub.application.port.output.UsuarioPersistencePort;
import com.tyse.e14_hub.application.port.output.UsuarioReadPort;
import com.tyse.e14_hub.application.service.AuthService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthBeanConfig {

    @Bean
    public AuthService authService(UsuarioReadPort readPort,
                                   UsuarioPersistencePort persistencePort,
                                   PasswordHasherPort passwordHasher,
                                   TokenGeneratorPort tokenGenerator) {
        return new AuthService(readPort, persistencePort, passwordHasher, tokenGenerator);
    }
}
