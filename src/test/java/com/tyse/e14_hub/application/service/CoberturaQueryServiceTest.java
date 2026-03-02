package com.tyse.e14_hub.application.service;

import com.tyse.e14_hub.application.port.output.CoberturaReadPort;
import com.tyse.e14_hub.domain.model.DepartamentoCobertura;
import com.tyse.e14_hub.domain.model.E14Procesado;
import com.tyse.e14_hub.domain.model.MesaDetalle;
import com.tyse.e14_hub.domain.model.MunicipioCobertura;
import com.tyse.e14_hub.domain.model.PuestoCobertura;
import com.tyse.e14_hub.domain.model.ResumenGeneral;
import com.tyse.e14_hub.domain.model.TipoE14;
import com.tyse.e14_hub.domain.model.ZonaCobertura;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CoberturaQueryServiceTest {

    @Mock private CoberturaReadPort readPort;

    private CoberturaQueryService service;

    @BeforeEach
    void setUp() {
        service = new CoberturaQueryService(readPort);
    }

    @Test
    void obtenerResumenSinFiltro() {
        when(readPort.obtenerResumen(null)).thenReturn(new ResumenGeneral(100, 42, 42.0));

        var result = service.obtenerResumen(null);

        assertEquals(100, result.totalMesas());
        verify(readPort).obtenerResumen(null);
    }

    @Test
    void obtenerResumenConFiltroTipo() {
        when(readPort.obtenerResumen(TipoE14.SENADO)).thenReturn(new ResumenGeneral(100, 20, 20.0));

        var result = service.obtenerResumen(TipoE14.SENADO);

        assertEquals(20, result.mesasProcesadas());
        verify(readPort).obtenerResumen(TipoE14.SENADO);
    }

    @Test
    void listarDepartamentosDelegaConTipo() {
        var deptos = List.of(
                new DepartamentoCobertura(5, "Antioquia", 500, 250, 50.0, 3000000)
        );
        when(readPort.listarDepartamentos(TipoE14.CAMARA)).thenReturn(deptos);

        var result = service.listarDepartamentos(TipoE14.CAMARA);

        assertEquals(1, result.size());
        verify(readPort).listarDepartamentos(TipoE14.CAMARA);
    }

    @Test
    void listarMunicipiosDelegaConParametros() {
        var municipios = List.of(
                new MunicipioCobertura(5, 1, "Antioquia", "Medellin", 200, 100, 50.0)
        );
        when(readPort.listarMunicipios(5, null)).thenReturn(municipios);

        var result = service.listarMunicipios(5, null);

        assertEquals("Medellin", result.getFirst().nomMipio());
        verify(readPort).listarMunicipios(5, null);
    }

    @Test
    void listarZonasDelegaConParametros() {
        var zonas = List.of(
                new ZonaCobertura(5, 1, 1, "Antioquia", "Medellin", 50, 25, 50.0)
        );
        when(readPort.listarZonas(5, 1, TipoE14.PRESIDENTE)).thenReturn(zonas);

        var result = service.listarZonas(5, 1, TipoE14.PRESIDENTE);

        assertEquals(1, result.size());
        verify(readPort).listarZonas(5, 1, TipoE14.PRESIDENTE);
    }

    @Test
    void listarPuestosDelegaConParametros() {
        var puestos = List.of(
                new PuestoCobertura(12345, 5, 1, 1, "01", "Antioquia", "Medellin",
                        "IE La Esperanza", 10, 5, 50.0, "Calle 10 #20-30")
        );
        when(readPort.listarPuestos(5, 1, 1, null)).thenReturn(puestos);

        var result = service.listarPuestos(5, 1, 1, null);

        assertEquals("IE La Esperanza", result.getFirst().nomPuesto());
        verify(readPort).listarPuestos(5, 1, 1, null);
    }

    @Test
    void listarMesasDelegaConPuestoIdYTipo() {
        var mesas = List.of(
                new MesaDetalle(100L, 1, "SENADO", "E14_SEN_X_05_001.pdf", "PROCESADO", LocalDateTime.of(2026, 1, 15, 10, 30)),
                new MesaDetalle(101L, 2, null, null, null, null)
        );
        when(readPort.listarMesas(12345, TipoE14.SENADO)).thenReturn(mesas);

        var result = service.listarMesas(12345, TipoE14.SENADO);

        assertEquals(2, result.size());
        assertEquals("SENADO", result.getFirst().tipo());
        verify(readPort).listarMesas(12345, TipoE14.SENADO);
    }

    @Test
    void buscarPuestosDelegaConTextoYTipo() {
        var puestos = List.of(
                new PuestoCobertura(12345, 5, 1, 1, "01", "Antioquia", "Medellin",
                        "IE La Esperanza", 10, 5, 50.0, "Calle 10 #20-30")
        );
        when(readPort.buscarPuestos("esperanza", null)).thenReturn(puestos);

        var result = service.buscarPuestos("esperanza", null);

        assertEquals(1, result.size());
        verify(readPort).buscarPuestos("esperanza", null);
    }

    @Test
    void listarProcesadosDelegaConTipo() {
        var procesados = List.of(
                new E14Procesado(1L, "E14_SEN_X_05_001.pdf", "SENADO", "RECIBIDO",
                        5, "Antioquia", 1, "Medellin", 1,
                        LocalDateTime.of(2026, 1, 15, 10, 30), null)
        );
        when(readPort.listarProcesados(TipoE14.SENADO)).thenReturn(procesados);

        var result = service.listarProcesados(TipoE14.SENADO);

        assertEquals(1, result.size());
        assertEquals("E14_SEN_X_05_001.pdf", result.getFirst().e14Name());
        verify(readPort).listarProcesados(TipoE14.SENADO);
    }
}
