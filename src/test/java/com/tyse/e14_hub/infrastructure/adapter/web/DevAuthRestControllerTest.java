package com.tyse.e14_hub.infrastructure.adapter.web;

import com.tyse.e14_hub.application.port.input.RegisterUsuarioUseCase;
import com.tyse.e14_hub.domain.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DevAuthRestControllerTest {

    @Mock private RegisterUsuarioUseCase registerUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new DevAuthRestController(registerUseCase))
                .setControllerAdvice(new AuthExceptionHandler())
                .build();
    }

    @Test
    void registerExitosoRetorna201() throws Exception {
        var saved = new Usuario(1L, "nuevo", "hashed", "Nuevo User", "VIEWER", true);
        when(registerUseCase.register("nuevo", "pass123", "Nuevo User", "VIEWER")).thenReturn(saved);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"nuevo","password":"pass123","nombreCompleto":"Nuevo User","rol":"VIEWER"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("nuevo"))
                .andExpect(jsonPath("$.nombreCompleto").value("Nuevo User"))
                .andExpect(jsonPath("$.rol").value("VIEWER"));
    }

    @Test
    void registerDuplicadoRetorna409() throws Exception {
        when(registerUseCase.register(eq("admin"), any(), any(), any()))
                .thenThrow(new IllegalArgumentException("El username 'admin' ya existe"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"pass123","nombreCompleto":"Admin","rol":"ADMIN"}
                                """))
                .andExpect(status().isConflict());
    }
}
