package com.tyse.e14_hub.infrastructure.adapter.persistence;

import com.tyse.e14_hub.application.port.output.E14ResultadoPersistencePort;
import com.tyse.e14_hub.domain.model.DivipolCode;
import com.tyse.e14_hub.domain.model.MotivoNoResuelto;
import com.tyse.e14_hub.domain.model.TipoE14;
import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.E14NoResueltoJpaEntity;
import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.E14ResultadoJpaEntity;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.DivipolJpaRepository;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.E14NoResueltoJpaRepository;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.E14ResultadoJpaRepository;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.MesaVotacionJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.logging.Logger;

@Component
public class JpaE14ResultadoPersistenceAdapter implements E14ResultadoPersistencePort {

    private static final Logger logger = Logger.getLogger(JpaE14ResultadoPersistenceAdapter.class.getName());

    private final E14ResultadoJpaRepository repository;
    private final E14NoResueltoJpaRepository noResueltoRepository;
    private final DivipolJpaRepository divipolRepository;
    private final MesaVotacionJpaRepository mesaVotacionRepository;

    public JpaE14ResultadoPersistenceAdapter(E14ResultadoJpaRepository repository,
                                              E14NoResueltoJpaRepository noResueltoRepository,
                                              DivipolJpaRepository divipolRepository,
                                              MesaVotacionJpaRepository mesaVotacionRepository) {
        this.repository = repository;
        this.noResueltoRepository = noResueltoRepository;
        this.divipolRepository = divipolRepository;
        this.mesaVotacionRepository = mesaVotacionRepository;
    }

    @Override
    public boolean save(String e14Name, DivipolCode divipol) {
        int codDepto = parseIntSafe(divipol.codigoDepartamento());
        int codMipio = parseIntSafe(divipol.codigoMunicipio());
        int codZona = parseIntSafe(divipol.zona());
        int mesa = parseIntSafe(divipol.mesa());

        // 1. Resolver puesto_id desde divipol
        var puestoOpt = divipolRepository.findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(
                codDepto, codMipio, codZona, divipol.puesto());

        if (puestoOpt.isEmpty()) {
            logger.warning(() -> "Divipol not found for codes: dep=" + codDepto
                    + " mun=" + codMipio + " zona=" + codZona + " puesto=" + divipol.puesto()
                    + " — saving as unresolved: " + e14Name);
            saveNoResuelto(e14Name, divipol, MotivoNoResuelto.DIVIPOL_NO_ENCONTRADA);
            return false;
        }

        int puestoId = puestoOpt.get().getIdDivipol();

        // 2. Resolver mesa_id desde mesa_votacion
        var mesaOpt = mesaVotacionRepository.findByPuestoIdAndNumeroMesa(puestoId, mesa);

        if (mesaOpt.isEmpty()) {
            logger.warning(() -> "Mesa not found for puesto_id=" + puestoId
                    + " numero_mesa=" + mesa + " — saving as unresolved: " + e14Name);
            saveNoResuelto(e14Name, divipol, MotivoNoResuelto.MESA_NO_ENCONTRADA);
            return false;
        }

        // 3. Extraer tipo del nombre del PDF
        var tipo = TipoE14.fromE14Name(e14Name);
        if (tipo == null) {
            logger.warning(() -> "Tipo E14 no reconocido en nombre: " + e14Name + " — saving as unresolved");
            saveNoResuelto(e14Name, divipol, MotivoNoResuelto.TIPO_NO_RECONOCIDO);
            return false;
        }

        // 4. Persistir e14_resultado con mesa_id y tipo
        var entity = new E14ResultadoJpaEntity();
        entity.setE14Name(e14Name);
        entity.setMesaId(mesaOpt.get().getId());
        entity.setTipo(tipo.name());
        entity.setEstado("RECIBIDO");

        var now = LocalDateTime.now();
        entity.setRecibidoAt(now);
        entity.setCreatedDate(now);
        entity.setLastModifiedDate(now);

        repository.save(entity);
        return true;
    }

    @Override
    public boolean existsByE14Name(String e14Name) {
        return repository.existsByE14Name(e14Name)
                || noResueltoRepository.existsByE14Name(e14Name);
    }

    @Override
    public boolean savePartido(String e14Name, String partido, String tipo, DivipolCode divipol) {
        int codDepto = parseIntSafe(divipol.codigoDepartamento());
        int codMipio = parseIntSafe(divipol.codigoMunicipio());
        int codZona = parseIntSafe(divipol.zona());
        int mesa = parseIntSafe(divipol.mesa());

        // 1. Resolver puesto_id desde divipol
        var puestoOpt = divipolRepository.findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(
                codDepto, codMipio, codZona, divipol.puesto());

        if (puestoOpt.isEmpty()) {
            logger.warning(() -> "Divipol not found for partido E-14: " + e14Name);
            saveNoResueltoPartido(e14Name, partido, divipol, MotivoNoResuelto.DIVIPOL_NO_ENCONTRADA);
            return false;
        }

        int puestoId = puestoOpt.get().getIdDivipol();

        // 2. Resolver mesa_id
        var mesaOpt = mesaVotacionRepository.findByPuestoIdAndNumeroMesa(puestoId, mesa);

        if (mesaOpt.isEmpty()) {
            logger.warning(() -> "Mesa not found for partido E-14: " + e14Name);
            saveNoResueltoPartido(e14Name, partido, divipol, MotivoNoResuelto.MESA_NO_ENCONTRADA);
            return false;
        }

        // 3. Validar tipo
        try {
            TipoE14.valueOf(tipo);
        } catch (IllegalArgumentException e) {
            logger.warning(() -> "Tipo no reconocido para partido E-14: " + tipo);
            saveNoResueltoPartido(e14Name, partido, divipol, MotivoNoResuelto.TIPO_NO_RECONOCIDO);
            return false;
        }

        // 4. Persistir con partido
        var entity = new E14ResultadoJpaEntity();
        entity.setE14Name(e14Name);
        entity.setMesaId(mesaOpt.get().getId());
        entity.setTipo(tipo);
        entity.setPartido(partido);
        entity.setEstado("RECIBIDO");

        var now = LocalDateTime.now();
        entity.setRecibidoAt(now);
        entity.setCreatedDate(now);
        entity.setLastModifiedDate(now);

        repository.save(entity);
        return true;
    }

    @Override
    public void saveNoResuelto(String e14Name, DivipolCode divipol, MotivoNoResuelto motivo) {
        var entity = new E14NoResueltoJpaEntity();
        entity.setE14Name(e14Name);
        entity.setCodDepto(divipol.codigoDepartamento());
        entity.setCodMipio(divipol.codigoMunicipio());
        entity.setZona(divipol.zona());
        entity.setPuesto(divipol.puesto());
        entity.setMesa(divipol.mesa());
        entity.setMotivo(motivo.name());
        entity.setCreatedDate(LocalDateTime.now());

        noResueltoRepository.save(entity);
    }

    @Override
    public void saveNoResueltoPartido(String e14Name, String partido, DivipolCode divipol, MotivoNoResuelto motivo) {
        var entity = new E14NoResueltoJpaEntity();
        entity.setE14Name(e14Name);
        entity.setPartido(partido);
        entity.setCodDepto(divipol.codigoDepartamento());
        entity.setCodMipio(divipol.codigoMunicipio());
        entity.setZona(divipol.zona());
        entity.setPuesto(divipol.puesto());
        entity.setMesa(divipol.mesa());
        entity.setMotivo(motivo.name());
        entity.setCreatedDate(LocalDateTime.now());

        noResueltoRepository.save(entity);
    }

    private static int parseIntSafe(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
