package com.tyse.e14_hub.application.port.output;

import com.tyse.e14_hub.domain.model.DepartamentoCobertura;
import com.tyse.e14_hub.domain.model.E14Procesado;
import com.tyse.e14_hub.domain.model.MesaDetalle;
import com.tyse.e14_hub.domain.model.MunicipioCobertura;
import com.tyse.e14_hub.domain.model.PuestoCobertura;
import com.tyse.e14_hub.domain.model.ResumenGeneral;
import com.tyse.e14_hub.domain.model.TipoE14;
import com.tyse.e14_hub.domain.model.ZonaCobertura;

import java.util.List;

public interface CoberturaReadPort {

    ResumenGeneral obtenerResumen(TipoE14 tipo);

    List<DepartamentoCobertura> listarDepartamentos(TipoE14 tipo);

    List<MunicipioCobertura> listarMunicipios(int codDepto, TipoE14 tipo);

    List<ZonaCobertura> listarZonas(int codDepto, int codMipio, TipoE14 tipo);

    List<PuestoCobertura> listarPuestos(int codDepto, int codMipio, int codZona, TipoE14 tipo);

    List<MesaDetalle> listarMesas(int puestoId, TipoE14 tipo);

    List<PuestoCobertura> buscarPuestos(String texto, TipoE14 tipo);

    List<E14Procesado> listarProcesados(TipoE14 tipo);
}
