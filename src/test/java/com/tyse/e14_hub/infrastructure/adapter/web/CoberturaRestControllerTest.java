package com.tyse.e14_hub.infrastructure.adapter.web;

import com.tyse.e14_hub.application.port.input.CoberturaQueryPort;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CoberturaRestControllerTest {

    @Mock private CoberturaQueryPort queryPort;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new CoberturaRestController(queryPort))
                .build();
    }

    @Test
    void resumenSinFiltro() throws Exception {
        when(queryPort.obtenerResumen(null)).thenReturn(new ResumenGeneral(1000, 420, 42.0));

        mockMvc.perform(get("/api/cobertura/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMesas").value(1000))
                .andExpect(jsonPath("$.mesasProcesadas").value(420));
    }

    @Test
    void resumenFiltradoPorTipo() throws Exception {
        when(queryPort.obtenerResumen(TipoE14.SENADO)).thenReturn(new ResumenGeneral(1000, 200, 20.0));

        mockMvc.perform(get("/api/cobertura/resumen").param("tipo", "SENADO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mesasProcesadas").value(200));
    }

    @Test
    void departamentosDevuelveLista() throws Exception {
        when(queryPort.listarDepartamentos(null)).thenReturn(List.of(
                new DepartamentoCobertura(5, "Antioquia", 500, 250, 50.0, 3000000),
                new DepartamentoCobertura(11, "Bogota", 800, 400, 50.0, 5000000)
        ));

        mockMvc.perform(get("/api/cobertura/departamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Antioquia"));
    }

    @Test
    void municipiosFiltraPorDepartamento() throws Exception {
        when(queryPort.listarMunicipios(5, null)).thenReturn(List.of(
                new MunicipioCobertura(5, 1, "Antioquia", "Medellin", 200, 100, 50.0)
        ));

        mockMvc.perform(get("/api/cobertura/departamentos/5/municipios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomMipio").value("Medellin"));
    }

    @Test
    void zonasFiltraPorDeptoYMunicipio() throws Exception {
        when(queryPort.listarZonas(5, 1, null)).thenReturn(List.of(
                new ZonaCobertura(5, 1, 1, "Antioquia", "Medellin", 50, 25, 50.0)
        ));

        mockMvc.perform(get("/api/cobertura/departamentos/5/municipios/1/zonas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codZona").value(1));
    }

    @Test
    void puestosFiltraPorDeptoMipioZona() throws Exception {
        when(queryPort.listarPuestos(5, 1, 1, null)).thenReturn(List.of(
                new PuestoCobertura(12345, 5, 1, 1, "01", "Antioquia", "Medellin",
                        "IE La Esperanza", 10, 5, 50.0, "Calle 10 #20-30")
        ));

        mockMvc.perform(get("/api/cobertura/departamentos/5/municipios/1/zonas/1/puestos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomPuesto").value("IE La Esperanza"));
    }

    @Test
    void mesasDevuelveDetallesConTipo() throws Exception {
        when(queryPort.listarMesas(12345, null)).thenReturn(List.of(
                new MesaDetalle(100L, 1, "SENADO", "E14_SEN_X_05_001.pdf", "PROCESADO",
                        LocalDateTime.of(2026, 1, 15, 10, 30)),
                new MesaDetalle(101L, 2, null, null, null, null)
        ));

        mockMvc.perform(get("/api/cobertura/puestos/12345/mesas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].tipo").value("SENADO"))
                .andExpect(jsonPath("$[0].estado").value("PROCESADO"))
                .andExpect(jsonPath("$[1].e14Name").isEmpty());
    }

    @Test
    void buscarDevuelveResultados() throws Exception {
        when(queryPort.buscarPuestos("esperanza", null)).thenReturn(List.of(
                new PuestoCobertura(12345, 5, 1, 1, "01", "Antioquia", "Medellin",
                        "IE La Esperanza", 10, 5, 50.0, "Calle 10 #20-30")
        ));

        mockMvc.perform(get("/api/cobertura/buscar").param("q", "esperanza"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomPuesto").value("IE La Esperanza"));
    }

    @Test
    void procesadosDevuelveLista() throws Exception {
        when(queryPort.listarProcesados(null)).thenReturn(List.of(
                new E14Procesado(1L, "E14_SEN_X_05_001.pdf", "SENADO", "RECIBIDO",
                        5, "Antioquia", 1, "Medellin", 1,
                        LocalDateTime.of(2026, 1, 15, 10, 30), null)
        ));

        mockMvc.perform(get("/api/cobertura/procesados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].e14Name").value("E14_SEN_X_05_001.pdf"))
                .andExpect(jsonPath("$[0].tipo").value("SENADO"));
    }
}
