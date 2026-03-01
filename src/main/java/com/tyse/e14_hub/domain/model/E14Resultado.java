package com.tyse.e14_hub.domain.model;

import java.time.LocalDateTime;

/**
 * Entidad de dominio que representa un E-14 procesado y registrado.
 */
public record E14Resultado(
        String e14Name,
        DivipolCode divipol,
        String estado,
        LocalDateTime recibidoAt
) {}
