package com.tyse.e14_hub.infrastructure.adapter.web;

import com.tyse.e14_hub.application.port.input.LoginUseCase;
import com.tyse.e14_hub.domain.exception.AuthenticationFailedException;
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
class AuthRestControllerTest {

    @Mock private LoginUseCase loginUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new AuthRestController(loginUseCase))
                .setControllerAdvice(new AuthExceptionHandler())
                .build();
    }

    @Test
    void loginExitosoRetornaToken() throws Exception {
        when(loginUseCase.login("admin", "secret123")).thenReturn("jwt.test.token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"secret123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt.test.token"));

        verify(loginUseCase).login("admin", "secret123");
    }

    @Test
    void loginFallidoRetorna401() throws Exception {
        when(loginUseCase.login("admin", "wrong"))
                .thenThrow(new AuthenticationFailedException("Credenciales invalidas"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized());
    }
}
