package com.tyse.e14_hub.application.port.input;

import com.tyse.e14_hub.domain.model.DepartamentoCobertura;
import com.tyse.e14_hub.domain.model.MunicipioCobertura;
import com.tyse.e14_hub.domain.model.ResumenGeneral;
import com.tyse.e14_hub.domain.model.TipoE14;

import java.util.List;

public interface CoberturaPartidoQueryPort {

    List<String> listarPartidos();

    ResumenGeneral obtenerResumenPartido(String partido, TipoE14 tipo);

    List<DepartamentoCobertura> listarDepartamentosPartido(String partido, TipoE14 tipo);

    List<MunicipioCobertura> listarMunicipiosPartido(String partido, int codDepto, TipoE14 tipo);
}
