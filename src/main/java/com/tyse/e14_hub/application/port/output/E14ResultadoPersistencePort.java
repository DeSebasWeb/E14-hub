package com.tyse.e14_hub.application.port.output;

import com.tyse.e14_hub.domain.model.DivipolCode;
import com.tyse.e14_hub.domain.model.MotivoNoResuelto;

public interface E14ResultadoPersistencePort {

    boolean save(String e14Name, DivipolCode divipol);

    boolean existsByE14Name(String e14Name);

    void saveNoResuelto(String e14Name, DivipolCode divipol, MotivoNoResuelto motivo);

    boolean savePartido(String e14Name, String partido, String tipo, DivipolCode divipol);

    void saveNoResueltoPartido(String e14Name, String partido, DivipolCode divipol, MotivoNoResuelto motivo);
}
