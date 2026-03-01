package com.tyse.e14_hub.domain.model;

public record PuestoCobertura(
        int idDivipol,
        int codDepto,
        int codMipio,
        int codZona,
        String codPuesto,
        String nomDepto,
        String nomMipio,
        String nomPuesto,
        long totalMesas,
        long mesasProcesadas,
        double porcentaje,
        String direccion
) {}
