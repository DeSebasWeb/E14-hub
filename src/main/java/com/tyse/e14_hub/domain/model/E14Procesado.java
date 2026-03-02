package com.tyse.e14_hub.domain.model;

import java.time.LocalDateTime;

public record E14Procesado(
        long id,
        String e14Name,
        String tipo,
        String estado,
        int codDepto,
        String nomDepto,
        int codMipio,
        String nomMipio,
        int numeroMesa,
        LocalDateTime recibidoAt,
        String partido
) {}
