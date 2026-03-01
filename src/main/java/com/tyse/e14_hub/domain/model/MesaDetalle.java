package com.tyse.e14_hub.domain.model;

import java.time.LocalDateTime;

public record MesaDetalle(
        long mesaId,
        int numeroMesa,
        String tipo,
        String e14Name,
        String estado,
        LocalDateTime recibidoAt
) {}
