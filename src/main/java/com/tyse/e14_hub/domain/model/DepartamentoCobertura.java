package com.tyse.e14_hub.domain.model;

public record DepartamentoCobertura(
        int codDepto,
        String nombre,
        long totalMesas,
        long mesasProcesadas,
        double porcentaje,
        long potencialTotal
) {}
