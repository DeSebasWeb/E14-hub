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
@Tag(name = "Cobertura", description = "Consulta de cobertura de procesamiento de E-14 por nivel geográfico")
public class CoberturaRestController {

    private final CoberturaQueryPort coberturaQuery;

    public CoberturaRestController(CoberturaQueryPort coberturaQuery) {
        this.coberturaQuery = coberturaQuery;
    }

    @GetMapping("/resumen")
    @Operation(summary = "Resumen general de cobertura",
            description = "Retorna el total de mesas, mesas procesadas y porcentaje de cobertura. "
                    + "Opcionalmente se puede filtrar por tipo de E-14.")
    public ResumenGeneral resumen(
            @Parameter(description = "Tipo de E-14 para filtrar (SENADO, CAMARA, PRESIDENTE, etc.)")
            @RequestParam(required = false) TipoE14 tipo) {
        return coberturaQuery.obtenerResumen(tipo);
    }

    @GetMapping("/departamentos")
    @Operation(summary = "Listar departamentos con cobertura",
            description = "Retorna todos los departamentos con su conteo de mesas totales, "
                    + "procesadas y porcentaje de cobertura.")
    public List<DepartamentoCobertura> departamentos(
            @Parameter(description = "Tipo de E-14 para filtrar")
            @RequestParam(required = false) TipoE14 tipo) {
        return coberturaQuery.listarDepartamentos(tipo);
    }

    @GetMapping("/departamentos/{codDepto}/municipios")
    @Operation(summary = "Listar municipios de un departamento",
            description = "Retorna los municipios del departamento indicado con su cobertura de procesamiento.")
    public List<MunicipioCobertura> municipios(
            @Parameter(description = "Código DANE del departamento", example = "5")
            @PathVariable int codDepto,
            @Parameter(description = "Tipo de E-14 para filtrar")
            @RequestParam(required = false) TipoE14 tipo) {
        return coberturaQuery.listarMunicipios(codDepto, tipo);
    }

    @GetMapping("/departamentos/{codDepto}/municipios/{codMipio}/zonas")
    @Operation(summary = "Listar zonas de un municipio",
            description = "Retorna las zonas electorales del municipio indicado con su cobertura.")
    public List<ZonaCobertura> zonas(
            @Parameter(description = "Código DANE del departamento", example = "5")
            @PathVariable int codDepto,
            @Parameter(description = "Código DANE del municipio", example = "1")
            @PathVariable int codMipio,
            @Parameter(description = "Tipo de E-14 para filtrar")
            @RequestParam(required = false) TipoE14 tipo) {
        return coberturaQuery.listarZonas(codDepto, codMipio, tipo);
    }

    @GetMapping("/departamentos/{codDepto}/municipios/{codMipio}/zonas/{codZona}/puestos")
    @Operation(summary = "Listar puestos de votación de una zona",
            description = "Retorna los puestos de votación de la zona indicada con nombre, "
                    + "dirección y cobertura de procesamiento.")
    public List<PuestoCobertura> puestos(
            @Parameter(description = "Código DANE del departamento", example = "5")
            @PathVariable int codDepto,
            @Parameter(description = "Código DANE del municipio", example = "1")
            @PathVariable int codMipio,
            @Parameter(description = "Código de zona electoral", example = "1")
            @PathVariable int codZona,
            @Parameter(description = "Tipo de E-14 para filtrar")
            @RequestParam(required = false) TipoE14 tipo) {
        return coberturaQuery.listarPuestos(codDepto, codMipio, codZona, tipo);
    }

    @GetMapping("/puestos/{puestoId}/mesas")
    @Operation(summary = "Listar mesas de un puesto de votación",
            description = "Retorna el detalle de cada mesa del puesto: número, tipo de E-14 procesado, "
                    + "nombre del archivo PDF, estado y fecha de recepción.")
    public List<MesaDetalle> mesas(
            @Parameter(description = "ID del puesto de votación (iddivipol)", example = "12345")
            @PathVariable int puestoId,
            @Parameter(description = "Tipo de E-14 para filtrar")
            @RequestParam(required = false) TipoE14 tipo) {
        return coberturaQuery.listarMesas(puestoId, tipo);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar puestos de votación por texto",
            description = "Búsqueda full-text en español sobre nombres de puestos, municipios y departamentos. "
                    + "Retorna máximo 20 resultados ordenados por relevancia.")
    public List<PuestoCobertura> buscar(
            @Parameter(description = "Texto de búsqueda (ej: 'esperanza', 'colegio medellin')", example = "esperanza")
            @RequestParam String q,
            @Parameter(description = "Tipo de E-14 para filtrar")
            @RequestParam(required = false) TipoE14 tipo) {
        return coberturaQuery.buscarPuestos(q, tipo);
    }

    @GetMapping("/procesados")
    @Operation(summary = "Listar E-14 procesados",
            description = "Retorna la lista de E-14 que han sido procesados correctamente, "
                    + "con información del archivo PDF, tipo, estado, ubicación geográfica y fecha de recepción. "
                    + "Ordenados por fecha de recepción descendente.")
    public List<E14Procesado> procesados(
            @Parameter(description = "Tipo de E-14 para filtrar")
            @RequestParam(required = false) TipoE14 tipo) {
        return coberturaQuery.listarProcesados(tipo);
    }
}
