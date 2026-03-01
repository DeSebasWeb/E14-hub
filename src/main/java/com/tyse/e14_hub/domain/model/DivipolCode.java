package com.tyse.e14_hub.domain.model;

/**
 * Value object que representa los códigos DIVIPOL de una ubicación electoral.
 */
public record DivipolCode(
        String codigoDepartamento,
        String codigoMunicipio,
        String zona,
        String puesto,
        String mesa
) {}
