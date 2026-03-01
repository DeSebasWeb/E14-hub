package com.tyse.e14_hub.application.port.input;

import com.tyse.e14_hub.domain.model.DivipolCode;

/**
 * Puerto de entrada para registrar un E-14 procesado.
 */
public interface RegisterE14UseCase {

    /**
     * Registra un E-14 procesado recibido desde Kafka.
     *
     * @param e14Name nombre del archivo PDF procesado
     * @param divipol códigos DIVIPOL extraídos del documento
     */
    void registerE14(String e14Name, DivipolCode divipol);
}
