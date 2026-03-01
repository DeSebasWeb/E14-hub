package com.tyse.e14_hub.domain.model;

public record ZonaCobertura(
        int codDepto,
        int codMipio,
        int codZona,
        String nomDepto,
        String nomMipio,
        long totalMesas,
        long mesasProcesadas,
        double porcentaje
) {}
