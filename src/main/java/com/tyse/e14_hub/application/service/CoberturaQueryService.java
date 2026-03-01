package com.tyse.e14_hub.application.service;

import com.tyse.e14_hub.application.port.input.CoberturaQueryPort;
import com.tyse.e14_hub.application.port.output.CoberturaReadPort;
import com.tyse.e14_hub.domain.model.DepartamentoCobertura;
import com.tyse.e14_hub.domain.model.E14Procesado;
import com.tyse.e14_hub.domain.model.MesaDetalle;
import com.tyse.e14_hub.domain.model.MunicipioCobertura;
import com.tyse.e14_hub.domain.model.PuestoCobertura;
import com.tyse.e14_hub.domain.model.ResumenGeneral;
import com.tyse.e14_hub.domain.model.TipoE14;
import com.tyse.e14_hub.domain.model.ZonaCobertura;

import java.util.List;

public class CoberturaQueryService implements CoberturaQueryPort {

    private final CoberturaReadPort readPort;

    public CoberturaQueryService(CoberturaReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public ResumenGeneral obtenerResumen(TipoE14 tipo) {
        return readPort.obtenerResumen(tipo);
    }

    @Override
    public List<DepartamentoCobertura> listarDepartamentos(TipoE14 tipo) {
        return readPort.listarDepartamentos(tipo);
    }

    @Override
    public List<MunicipioCobertura> listarMunicipios(int codDepto, TipoE14 tipo) {
        return readPort.listarMunicipios(codDepto, tipo);
    }

    @Override
    public List<ZonaCobertura> listarZonas(int codDepto, int codMipio, TipoE14 tipo) {
        return readPort.listarZonas(codDepto, codMipio, tipo);
    }

    @Override
    public List<PuestoCobertura> listarPuestos(int codDepto, int codMipio, int codZona, TipoE14 tipo) {
        return readPort.listarPuestos(codDepto, codMipio, codZona, tipo);
    }

    @Override
    public List<MesaDetalle> listarMesas(int puestoId, TipoE14 tipo) {
        return readPort.listarMesas(puestoId, tipo);
    }

    @Override
    public List<PuestoCobertura> buscarPuestos(String texto, TipoE14 tipo) {
        return readPort.buscarPuestos(texto, tipo);
    }

    @Override
    public List<E14Procesado> listarProcesados(TipoE14 tipo) {
        return readPort.listarProcesados(tipo);
    }
}
