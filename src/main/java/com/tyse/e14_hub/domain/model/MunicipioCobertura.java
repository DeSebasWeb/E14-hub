package com.tyse.e14_hub.domain.model;

public record MunicipioCobertura(
        int codDepto,
        int codMipio,
        String nomDepto,
        String nomMipio,
        long totalMesas,
        long mesasProcesadas,
        double porcentaje
) {}
