package com.tyse.e14_hub.infrastructure.adapter.web;

import com.tyse.e14_hub.application.port.input.CoberturaPartidoQueryPort;
import com.tyse.e14_hub.domain.model.DepartamentoCobertura;
import com.tyse.e14_hub.domain.model.MunicipioCobertura;
import com.tyse.e14_hub.domain.model.ResumenGeneral;
import com.tyse.e14_hub.domain.model.TipoE14;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cobertura")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Cobertura Partidos", description = "Consulta de cobertura de procesamiento de E-14 por partido político")
public class CoberturaPartidoRestController {

    private final CoberturaPartidoQueryPort coberturaPartidoQuery;

    public CoberturaPartidoRestController(CoberturaPartidoQueryPort coberturaPartidoQuery) {
        this.coberturaPartidoQuery = coberturaPartidoQuery;
    }

    @GetMapping("/partidos")
    @Operation(summary = "Listar partidos con E-14 procesados",
            description = "Retorna la lista de partidos políticos que tienen al menos un E-14 procesado.")
    public List<String> partidos() {
        return coberturaPartidoQuery.listarPartidos();
    }

    @GetMapping("/partido/{partido}/resumen")
    @Operation(summary = "Resumen de cobertura por partido",
            description = "Retorna el total de mesas, mesas procesadas y porcentaje de cobertura "
                    + "para un partido político específico.")
    public ResumenGeneral resumenPartido(
            @Parameter(description = "Nombre del partido político", example = "pacto-historico")
            @PathVariable String partido,
            @Parameter(description = "Tipo de E-14 para filtrar (SENADO, CAMARA)")
            @RequestParam(required = false) TipoE14 tipo) {
        return coberturaPartidoQuery.obtenerResumenPartido(partido, tipo);
    }

    @GetMapping("/partido/{partido}/departamentos")
    @Operation(summary = "Departamentos con cobertura por partido",
            description = "Retorna todos los departamentos con su conteo de mesas procesadas "
                    + "para un partido político específico.")
    public List<DepartamentoCobertura> departamentosPartido(
            @Parameter(description = "Nombre del partido político", example = "pacto-historico")
            @PathVariable String partido,
            @Parameter(description = "Tipo de E-14 para filtrar (SENADO, CAMARA)")
            @RequestParam(required = false) TipoE14 tipo) {
        return coberturaPartidoQuery.listarDepartamentosPartido(partido, tipo);
    }

    @GetMapping("/partido/{partido}/departamento/{codDepto}/municipios")
    @Operation(summary = "Municipios con cobertura por partido",
            description = "Retorna los municipios del departamento indicado con su cobertura "
                    + "para un partido político específico.")
    public List<MunicipioCobertura> municipiosPartido(
            @Parameter(description = "Nombre del partido político", example = "pacto-historico")
            @PathVariable String partido,
            @Parameter(description = "Código DANE del departamento", example = "5")
            @PathVariable int codDepto,
            @Parameter(description = "Tipo de E-14 para filtrar (SENADO, CAMARA)")
            @RequestParam(required = false) TipoE14 tipo) {
        return coberturaPartidoQuery.listarMunicipiosPartido(partido, codDepto, tipo);
    }
}
