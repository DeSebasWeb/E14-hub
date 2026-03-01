package com.tyse.e14_hub.domain.model;

public record Usuario(
        Long id,
        String username,
        String passwordHash,
        String nombreCompleto,
        String rol,
        boolean activo
) {}
