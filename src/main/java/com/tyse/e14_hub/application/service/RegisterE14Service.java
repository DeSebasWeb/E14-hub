package com.tyse.e14_hub.application.service;

import com.tyse.e14_hub.application.port.input.RegisterE14UseCase;
import com.tyse.e14_hub.application.port.output.E14ResultadoPersistencePort;
import com.tyse.e14_hub.domain.model.DivipolCode;

import java.util.logging.Logger;

/**
 * Implementación del caso de uso: registrar un E-14 procesado.
 * Idempotente: si el E-14 ya fue registrado, lo ignora silenciosamente.
 */
public class RegisterE14Service implements RegisterE14UseCase {

    private static final Logger logger = Logger.getLogger(RegisterE14Service.class.getName());

    private final E14ResultadoPersistencePort persistence;

    public RegisterE14Service(E14ResultadoPersistencePort persistence) {
        this.persistence = persistence;
    }

    @Override
    public void registerE14(String e14Name, DivipolCode divipol) {
        if (persistence.existsByE14Name(e14Name)) {
            logger.info(() -> "E-14 already registered, skipping: " + e14Name);
            return;
        }

        boolean saved = persistence.save(e14Name, divipol);
        if (saved) {
            logger.info(() -> "E-14 registered: " + e14Name
                    + " [dep=" + divipol.codigoDepartamento()
                    + ", mun=" + divipol.codigoMunicipio()
                    + ", mesa=" + divipol.mesa() + "]");
        }
    }

    @Override
    public void registerPartidoE14(String partido, String archivo, String tipo, DivipolCode divipol) {
        String e14Name = partido + "-" + archivo;

        if (persistence.existsByE14Name(e14Name)) {
            logger.info(() -> "Partido E-14 already registered, skipping: " + e14Name);
            return;
        }

        boolean saved = persistence.savePartido(e14Name, partido, tipo, divipol);
        if (saved) {
            logger.info(() -> "Partido E-14 registered: " + e14Name
                    + " [partido=" + partido + ", tipo=" + tipo
                    + ", dep=" + divipol.codigoDepartamento()
                    + ", mesa=" + divipol.mesa() + "]");
        }
    }
}
