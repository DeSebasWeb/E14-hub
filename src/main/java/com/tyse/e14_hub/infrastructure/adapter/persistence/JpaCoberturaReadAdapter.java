package com.tyse.e14_hub.infrastructure.adapter.persistence;

import com.tyse.e14_hub.application.port.output.CoberturaReadPort;
import com.tyse.e14_hub.domain.model.DepartamentoCobertura;
import com.tyse.e14_hub.domain.model.E14Procesado;
import com.tyse.e14_hub.domain.model.MesaDetalle;
import com.tyse.e14_hub.domain.model.MunicipioCobertura;
import com.tyse.e14_hub.domain.model.PuestoCobertura;
import com.tyse.e14_hub.domain.model.ResumenGeneral;
import com.tyse.e14_hub.domain.model.TipoE14;
import com.tyse.e14_hub.domain.model.ZonaCobertura;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class JpaCoberturaReadAdapter implements CoberturaReadPort {

    private final JdbcClient jdbc;

    public JpaCoberturaReadAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public ResumenGeneral obtenerResumen(TipoE14 tipo) {
        return jdbc.sql("""
                SELECT
                  (SELECT count(*) FROM mesa_votacion WHERE activo = true) AS total_mesas,
                  (SELECT count(*) FROM e14_resultado er
                   WHERE er.partido IS NULL
                     AND (:tipo IS NULL OR er.tipo = :tipo)) AS mesas_procesadas
                """)
                .param("tipo", tipoParam(tipo))
                .query((rs, _) -> {
                    long total = rs.getLong("total_mesas");
                    long procesadas = rs.getLong("mesas_procesadas");
                    double porcentaje = total > 0 ? (procesadas * 100.0) / total : 0;
                    return new ResumenGeneral(total, procesadas, porcentaje);
                })
                .single();
    }

    @Override
    public List<DepartamentoCobertura> listarDepartamentos(TipoE14 tipo) {
        return jdbc.sql("""
                SELECT d.coddepto, d.nomdepto, d.mesas AS total_mesas, d.total_potencial,
                  COALESCE(e.procesadas, 0) AS mesas_procesadas
                FROM view_divipol_departamento d
                LEFT JOIN (
                  SELECT dv.coddepto, count(er.id) AS procesadas
                  FROM e14_resultado er
                  JOIN mesa_votacion mv ON mv.id = er.mesa_id
                  JOIN divipol dv ON dv.iddivipol = mv.puesto_id
                  WHERE dv.clase = 'P' AND er.partido IS NULL
                    AND (:tipo IS NULL OR er.tipo = :tipo)
                  GROUP BY dv.coddepto
                ) e ON e.coddepto = d.coddepto
                ORDER BY d.coddepto
                """)
                .param("tipo", tipoParam(tipo))
                .query((rs, _) -> {
                    long total = rs.getLong("total_mesas");
                    long procesadas = rs.getLong("mesas_procesadas");
                    double porcentaje = total > 0 ? (procesadas * 100.0) / total : 0;
                    return new DepartamentoCobertura(
                            rs.getInt("coddepto"),
                            rs.getString("nomdepto"),
                            total, procesadas, porcentaje,
                            rs.getLong("total_potencial"));
                })
                .list();
    }

    @Override
    public List<MunicipioCobertura> listarMunicipios(int codDepto, TipoE14 tipo) {
        return jdbc.sql("""
                SELECT d.coddepto, d.codmipio, d.nomdepto, d.nommipio, d.mesas AS total_mesas,
                  COALESCE(e.procesadas, 0) AS mesas_procesadas
                FROM view_divipol_municipio d
                LEFT JOIN (
                  SELECT dv.coddepto, dv.codmipio, count(er.id) AS procesadas
                  FROM e14_resultado er
                  JOIN mesa_votacion mv ON mv.id = er.mesa_id
                  JOIN divipol dv ON dv.iddivipol = mv.puesto_id
                  WHERE dv.clase = 'P' AND dv.coddepto = :codDepto
                    AND er.partido IS NULL
                    AND (:tipo IS NULL OR er.tipo = :tipo)
                  GROUP BY dv.coddepto, dv.codmipio
                ) e ON e.coddepto = d.coddepto AND e.codmipio = d.codmipio
                WHERE d.coddepto = :codDepto
                ORDER BY d.codmipio
                """)
                .param("codDepto", codDepto)
                .param("tipo", tipoParam(tipo))
                .query((rs, _) -> {
                    long total = rs.getLong("total_mesas");
                    long procesadas = rs.getLong("mesas_procesadas");
                    double porcentaje = total > 0 ? (procesadas * 100.0) / total : 0;
                    return new MunicipioCobertura(
                            rs.getInt("coddepto"), rs.getInt("codmipio"),
                            rs.getString("nomdepto"), rs.getString("nommipio"),
                            total, procesadas, porcentaje);
                })
                .list();
    }

    @Override
    public List<ZonaCobertura> listarZonas(int codDepto, int codMipio, TipoE14 tipo) {
        return jdbc.sql("""
                SELECT d.coddepto, d.codmipio, d.codzona, d.nomdepto, d.nommipio, d.mesas AS total_mesas,
                  COALESCE(e.procesadas, 0) AS mesas_procesadas
                FROM view_divipol_zona d
                LEFT JOIN (
                  SELECT dv.coddepto, dv.codmipio, dv.codzona, count(er.id) AS procesadas
                  FROM e14_resultado er
                  JOIN mesa_votacion mv ON mv.id = er.mesa_id
                  JOIN divipol dv ON dv.iddivipol = mv.puesto_id
                  WHERE dv.clase = 'P' AND dv.coddepto = :codDepto AND dv.codmipio = :codMipio
                    AND er.partido IS NULL
                    AND (:tipo IS NULL OR er.tipo = :tipo)
                  GROUP BY dv.coddepto, dv.codmipio, dv.codzona
                ) e ON e.coddepto = d.coddepto AND e.codmipio = d.codmipio AND e.codzona = d.codzona
                WHERE d.coddepto = :codDepto AND d.codmipio = :codMipio
                ORDER BY d.codzona
                """)
                .param("codDepto", codDepto)
                .param("codMipio", codMipio)
                .param("tipo", tipoParam(tipo))
                .query((rs, _) -> {
                    long total = rs.getLong("total_mesas");
                    long procesadas = rs.getLong("mesas_procesadas");
                    double porcentaje = total > 0 ? (procesadas * 100.0) / total : 0;
                    return new ZonaCobertura(
                            rs.getInt("coddepto"), rs.getInt("codmipio"), rs.getInt("codzona"),
                            rs.getString("nomdepto"), rs.getString("nommipio"),
                            total, procesadas, porcentaje);
                })
                .list();
    }

    @Override
    public List<PuestoCobertura> listarPuestos(int codDepto, int codMipio, int codZona, TipoE14 tipo) {
        return jdbc.sql("""
                SELECT d.iddivipol, d.coddepto, d.codmipio, d.codzona, d.codpuesto,
                  d.nomdepto, d.nommipio, d.nompuesto, d.mesas AS total_mesas,
                  COALESCE(e.procesadas, 0) AS mesas_procesadas,
                  dv2.direccion
                FROM view_divipol_puesto d
                LEFT JOIN (
                  SELECT mv.puesto_id, count(er.id) AS procesadas
                  FROM e14_resultado er
                  JOIN mesa_votacion mv ON mv.id = er.mesa_id
                  WHERE er.partido IS NULL
                    AND (:tipo IS NULL OR er.tipo = :tipo)
                  GROUP BY mv.puesto_id
                ) e ON e.puesto_id = d.iddivipol
                LEFT JOIN divipol dv2 ON dv2.iddivipol = d.iddivipol
                WHERE d.coddepto = :codDepto AND d.codmipio = :codMipio AND d.codzona = :codZona
                ORDER BY d.codpuesto
                """)
                .param("codDepto", codDepto)
                .param("codMipio", codMipio)
                .param("codZona", codZona)
                .param("tipo", tipoParam(tipo))
                .query((rs, _) -> mapPuestoCobertura(rs))
                .list();
    }

    @Override
    public List<MesaDetalle> listarMesas(int puestoId, TipoE14 tipo) {
        return jdbc.sql("""
                SELECT mv.id AS mesa_id, mv.numero_mesa, er.tipo, er.e14_name, er.estado, er.recibido_at
                FROM mesa_votacion mv
                LEFT JOIN e14_resultado er ON er.mesa_id = mv.id
                  AND er.partido IS NULL
                  AND (:tipo IS NULL OR er.tipo = :tipo)
                WHERE mv.puesto_id = :puestoId AND mv.activo = true
                ORDER BY mv.numero_mesa, er.tipo
                """)
                .param("puestoId", puestoId)
                .param("tipo", tipoParam(tipo))
                .query((rs, _) -> new MesaDetalle(
                        rs.getLong("mesa_id"),
                        rs.getInt("numero_mesa"),
                        rs.getString("tipo"),
                        rs.getString("e14_name"),
                        rs.getString("estado"),
                        rs.getObject("recibido_at", LocalDateTime.class)))
                .list();
    }

    @Override
    public List<PuestoCobertura> buscarPuestos(String texto, TipoE14 tipo) {
        return jdbc.sql("""
                SELECT d.iddivipol, d.coddepto, d.codmipio, d.codzona, d.codpuesto,
                  d.nomdepto, d.nommipio, d.nompuesto, d.nummesas AS total_mesas, d.direccion,
                  COALESCE(e.procesadas, 0) AS mesas_procesadas
                FROM divipol d
                LEFT JOIN (
                  SELECT mv.puesto_id, count(er.id) AS procesadas
                  FROM e14_resultado er
                  JOIN mesa_votacion mv ON mv.id = er.mesa_id
                  WHERE er.partido IS NULL
                    AND (:tipo IS NULL OR er.tipo = :tipo)
                  GROUP BY mv.puesto_id
                ) e ON e.puesto_id = d.iddivipol
                WHERE d.clase = 'P'
                  AND d.search_vector @@ plainto_tsquery('spanish', unaccent(:texto))
                ORDER BY ts_rank(d.search_vector, plainto_tsquery('spanish', unaccent(:texto))) DESC
                LIMIT 20
                """)
                .param("texto", texto)
                .param("tipo", tipoParam(tipo))
                .query((rs, _) -> mapPuestoCobertura(rs))
                .list();
    }

    @Override
    public List<E14Procesado> listarProcesados(TipoE14 tipo) {
        return jdbc.sql("""
                SELECT er.id, er.e14_name, er.tipo, er.estado, er.recibido_at,
                  dv.coddepto, dv.nomdepto, dv.codmipio, dv.nommipio,
                  mv.numero_mesa
                FROM e14_resultado er
                JOIN mesa_votacion mv ON mv.id = er.mesa_id
                JOIN divipol dv ON dv.iddivipol = mv.puesto_id
                WHERE dv.clase = 'P' AND er.partido IS NULL
                  AND (:tipo IS NULL OR er.tipo = :tipo)
                ORDER BY er.recibido_at DESC
                """)
                .param("tipo", tipoParam(tipo))
                .query((rs, _) -> new E14Procesado(
                        rs.getLong("id"),
                        rs.getString("e14_name"),
                        rs.getString("tipo"),
                        rs.getString("estado"),
                        rs.getInt("coddepto"),
                        rs.getString("nomdepto"),
                        rs.getInt("codmipio"),
                        rs.getString("nommipio"),
                        rs.getInt("numero_mesa"),
                        rs.getObject("recibido_at", LocalDateTime.class),
                        null))
                .list();
    }

    private static String tipoParam(TipoE14 tipo) {
        return tipo != null ? tipo.name() : null;
    }

    private PuestoCobertura mapPuestoCobertura(java.sql.ResultSet rs) throws java.sql.SQLException {
        long total = rs.getLong("total_mesas");
        long procesadas = rs.getLong("mesas_procesadas");
        double porcentaje = total > 0 ? (procesadas * 100.0) / total : 0;
        return new PuestoCobertura(
                rs.getInt("iddivipol"),
                rs.getInt("coddepto"), rs.getInt("codmipio"),
                rs.getInt("codzona"), rs.getString("codpuesto"),
                rs.getString("nomdepto"), rs.getString("nommipio"),
                rs.getString("nompuesto"),
                total, procesadas, porcentaje,
                rs.getString("direccion"));
    }
}
