package com.tyse.e14_hub.application.service;

import com.tyse.e14_hub.application.port.input.CoberturaPartidoQueryPort;
import com.tyse.e14_hub.application.port.output.CoberturaPartidoReadPort;
import com.tyse.e14_hub.domain.model.DepartamentoCobertura;
import com.tyse.e14_hub.domain.model.MunicipioCobertura;
import com.tyse.e14_hub.domain.model.ResumenGeneral;
import com.tyse.e14_hub.domain.model.TipoE14;

import java.util.List;

public class CoberturaPartidoQueryService implements CoberturaPartidoQueryPort {

    private final CoberturaPartidoReadPort readPort;

    public CoberturaPartidoQueryService(CoberturaPartidoReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public List<String> listarPartidos() {
        return readPort.listarPartidos();
    }

    @Override
    public ResumenGeneral obtenerResumenPartido(String partido, TipoE14 tipo) {
        return readPort.obtenerResumenPartido(partido, tipo);
    }

    @Override
    public List<DepartamentoCobertura> listarDepartamentosPartido(String partido, TipoE14 tipo) {
        return readPort.listarDepartamentosPartido(partido, tipo);
    }

    @Override
    public List<MunicipioCobertura> listarMunicipiosPartido(String partido, int codDepto, TipoE14 tipo) {
        return readPort.listarMunicipiosPartido(partido, codDepto, tipo);
    }
}
