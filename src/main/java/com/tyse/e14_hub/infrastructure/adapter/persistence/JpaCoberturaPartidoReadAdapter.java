package com.tyse.e14_hub.infrastructure.adapter.persistence;

import com.tyse.e14_hub.application.port.output.CoberturaPartidoReadPort;
import com.tyse.e14_hub.domain.model.DepartamentoCobertura;
import com.tyse.e14_hub.domain.model.MunicipioCobertura;
import com.tyse.e14_hub.domain.model.ResumenGeneral;
import com.tyse.e14_hub.domain.model.TipoE14;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JpaCoberturaPartidoReadAdapter implements CoberturaPartidoReadPort {

    private final JdbcClient jdbc;

    public JpaCoberturaPartidoReadAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<String> listarPartidos() {
        return jdbc.sql("""
                SELECT DISTINCT partido FROM e14_resultado
                WHERE partido IS NOT NULL
                ORDER BY partido
                """)
                .query((rs, _) -> rs.getString("partido"))
                .list();
    }

    @Override
    public ResumenGeneral obtenerResumenPartido(String partido, TipoE14 tipo) {
        return jdbc.sql("""
                SELECT
                  (SELECT count(*) FROM mesa_votacion WHERE activo = true) AS total_mesas,
                  (SELECT count(*) FROM e14_resultado er
                   WHERE er.partido = :partido
                     AND (:tipo IS NULL OR er.tipo = :tipo)) AS mesas_procesadas
                """)
                .param("partido", partido)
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
    public List<DepartamentoCobertura> listarDepartamentosPartido(String partido, TipoE14 tipo) {
        return jdbc.sql("""
                SELECT d.coddepto, d.nomdepto, d.mesas AS total_mesas, d.total_potencial,
                  COALESCE(e.procesadas, 0) AS mesas_procesadas
                FROM view_divipol_departamento d
                LEFT JOIN (
                  SELECT dv.coddepto, count(er.id) AS procesadas
                  FROM e14_resultado er
                  JOIN mesa_votacion mv ON mv.id = er.mesa_id
                  JOIN divipol dv ON dv.iddivipol = mv.puesto_id
                  WHERE dv.clase = 'P' AND er.partido = :partido
                    AND (:tipo IS NULL OR er.tipo = :tipo)
                  GROUP BY dv.coddepto
                ) e ON e.coddepto = d.coddepto
                ORDER BY d.coddepto
                """)
                .param("partido", partido)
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
    public List<MunicipioCobertura> listarMunicipiosPartido(String partido, int codDepto, TipoE14 tipo) {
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
                    AND er.partido = :partido
                    AND (:tipo IS NULL OR er.tipo = :tipo)
                  GROUP BY dv.coddepto, dv.codmipio
                ) e ON e.coddepto = d.coddepto AND e.codmipio = d.codmipio
                WHERE d.coddepto = :codDepto
                ORDER BY d.codmipio
                """)
                .param("partido", partido)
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

    private static String tipoParam(TipoE14 tipo) {
        return tipo != null ? tipo.name() : null;
    }
}
