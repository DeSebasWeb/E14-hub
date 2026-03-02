package com.tyse.e14_hub;

import com.tyse.e14_hub.application.service.RegisterE14Service;
import com.tyse.e14_hub.infrastructure.adapter.messaging.KafkaE14Consumer;
import com.tyse.e14_hub.infrastructure.adapter.persistence.JpaE14ResultadoPersistenceAdapter;
import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.DivipolJpaEntity;
import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.E14NoResueltoJpaEntity;
import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.E14ResultadoJpaEntity;
import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.MesaVotacionJpaEntity;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.DivipolJpaRepository;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.E14NoResueltoJpaRepository;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.E14ResultadoJpaRepository;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.MesaVotacionJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests End-to-End: simulan el flujo completo desde la recepción del evento Kafka
 * hasta la persistencia final en e14_resultado o e14_no_resuelto.
 *
 * Cadena completa: KafkaE14Consumer → RegisterE14Service → JpaE14ResultadoPersistenceAdapter
 *
 * Se utilizan mocks únicamente en las interfaces JPA (frontera de infraestructura),
 * mientras que toda la lógica de aplicación y adaptadores se ejecuta de forma real.
 */
@ExtendWith(MockitoExtension.class)
class RegisterE14FlowTest {

    @Mock private E14ResultadoJpaRepository resultadoRepo;
    @Mock private E14NoResueltoJpaRepository noResueltoRepo;
    @Mock private DivipolJpaRepository divipolRepo;
    @Mock private MesaVotacionJpaRepository mesaRepo;

    private KafkaE14Consumer consumer;

    @BeforeEach
    void setUp() {
        var persistence = new JpaE14ResultadoPersistenceAdapter(
                resultadoRepo, noResueltoRepo, divipolRepo, mesaRepo);
        var service = new RegisterE14Service(persistence);
        consumer = new KafkaE14Consumer(service);
    }

    // ========== Helpers ==========

    private void givenDivipolExists(int codDepto, int codMipio, int codZona, String codPuesto, int puestoId) {
        var entity = mock(DivipolJpaEntity.class);
        when(entity.getIdDivipol()).thenReturn(puestoId);
        when(divipolRepo.findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(codDepto, codMipio, codZona, codPuesto))
                .thenReturn(Optional.of(entity));
    }

    private void givenDivipolNotFound(int codDepto, int codMipio, int codZona, String codPuesto) {
        when(divipolRepo.findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(codDepto, codMipio, codZona, codPuesto))
                .thenReturn(Optional.empty());
    }

    private void givenMesaExists(int puestoId, int numeroMesa, long mesaId) {
        var entity = mock(MesaVotacionJpaEntity.class);
        lenient().when(entity.getId()).thenReturn(mesaId);
        when(mesaRepo.findByPuestoIdAndNumeroMesa(puestoId, numeroMesa))
                .thenReturn(Optional.of(entity));
    }

    private void givenMesaNotFound(int puestoId, int numeroMesa) {
        when(mesaRepo.findByPuestoIdAndNumeroMesa(puestoId, numeroMesa))
                .thenReturn(Optional.empty());
    }

    private void givenE14NotRegistered() {
        when(resultadoRepo.existsByE14Name(anyString())).thenReturn(false);
        lenient().when(noResueltoRepo.existsByE14Name(anyString())).thenReturn(false);
    }

    private void givenE14AlreadyRegistered(String e14Name) {
        when(resultadoRepo.existsByE14Name(e14Name)).thenReturn(true);
    }

    private static Map<String, Object> regularEvent(String e14Name,
                                                      String codDepto, String codMipio,
                                                      String zona, String puesto, String mesa) {
        Map<String, Object> event = new HashMap<>();
        event.put("e14Name", e14Name);
        event.put("divipol", Map.of(
                "codigoDepartamento", codDepto,
                "codigoMunicipio", codMipio,
                "zona", zona,
                "puesto", puesto,
                "mesa", mesa
        ));
        return event;
    }

    private static Map<String, Object> partidoEvent(String partido, String archivo, String tipo,
                                                      String codDepto, String codMipio,
                                                      String zona, String puesto, String mesa) {
        Map<String, Object> event = new HashMap<>();
        event.put("partido", partido);
        event.put("archivo", archivo);
        event.put("tipo", tipo);
        event.put("divipol", Map.of(
                "codigoDepartamento", codDepto,
                "codigoMunicipio", codMipio,
                "zona", zona,
                "puesto", puesto,
                "mesa", mesa
        ));
        return event;
    }

    // ========================================================================
    // E-14 Regular: flujo completo Kafka → Service → Persistence
    // ========================================================================

    @Nested
    class FlujoRegularE14 {

        @Test
        void eventoRegularValidoPersisteSenado() {
            givenE14NotRegistered();
            givenDivipolExists(72, 1, 0, "00", 12345);
            givenMesaExists(12345, 30, 500L);

            consumer.onE14Processed(regularEvent("E14_SEN_X_72_001.pdf", "72", "001", "0", "00", "030"));

            var captor = ArgumentCaptor.forClass(E14ResultadoJpaEntity.class);
            verify(resultadoRepo).save(captor.capture());
            var saved = captor.getValue();

            assertEquals("E14_SEN_X_72_001.pdf", saved.getE14Name());
            assertEquals("SENADO", saved.getTipo());
            assertEquals(500L, saved.getMesaId());
            assertNull(saved.getPartido());
            assertEquals("RECIBIDO", saved.getEstado());
            assertNotNull(saved.getRecibidoAt());
        }

        @Test
        void eventoRegularValidoPersisteCamara() {
            givenE14NotRegistered();
            givenDivipolExists(5, 1, 1, "02", 9999);
            givenMesaExists(9999, 5, 200L);

            consumer.onE14Processed(regularEvent("E14_CAM_X_05_001.pdf", "05", "001", "1", "02", "005"));

            var captor = ArgumentCaptor.forClass(E14ResultadoJpaEntity.class);
            verify(resultadoRepo).save(captor.capture());
            assertEquals("CAMARA", captor.getValue().getTipo());
            assertEquals(200L, captor.getValue().getMesaId());
        }

        @Test
        void eventoRegularValidoPersistePresidente() {
            givenE14NotRegistered();
            givenDivipolExists(11, 1, 0, "01", 7777);
            givenMesaExists(7777, 1, 300L);

            consumer.onE14Processed(regularEvent("E14_PRE_X_11_001.pdf", "11", "001", "0", "01", "001"));

            var captor = ArgumentCaptor.forClass(E14ResultadoJpaEntity.class);
            verify(resultadoRepo).save(captor.capture());
            assertEquals("PRESIDENTE", captor.getValue().getTipo());
        }

        @Test
        void eventoRegularDuplicadoNoGuardaDosVeces() {
            givenE14AlreadyRegistered("E14_SEN_X_72_001.pdf");

            consumer.onE14Processed(regularEvent("E14_SEN_X_72_001.pdf", "72", "001", "0", "00", "030"));

            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
            verify(noResueltoRepo, never()).save(any(E14NoResueltoJpaEntity.class));
        }

        @Test
        void eventoRegularConDivipolNoEncontradaGuardaNoResuelto() {
            givenE14NotRegistered();
            givenDivipolNotFound(72, 1, 0, "00");

            consumer.onE14Processed(regularEvent("E14_SEN_X_72_001.pdf", "72", "001", "0", "00", "030"));

            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));

            var captor = ArgumentCaptor.forClass(E14NoResueltoJpaEntity.class);
            verify(noResueltoRepo).save(captor.capture());
            assertEquals("E14_SEN_X_72_001.pdf", captor.getValue().getE14Name());
            assertEquals("DIVIPOL_NO_ENCONTRADA", captor.getValue().getMotivo());
            assertNull(captor.getValue().getPartido());
        }

        @Test
        void eventoRegularConMesaNoEncontradaGuardaNoResuelto() {
            givenE14NotRegistered();
            givenDivipolExists(72, 1, 0, "00", 12345);
            givenMesaNotFound(12345, 30);

            consumer.onE14Processed(regularEvent("E14_SEN_X_72_001.pdf", "72", "001", "0", "00", "030"));

            var captor = ArgumentCaptor.forClass(E14NoResueltoJpaEntity.class);
            verify(noResueltoRepo).save(captor.capture());
            assertEquals("MESA_NO_ENCONTRADA", captor.getValue().getMotivo());
        }

        @Test
        void eventoRegularConTipoNoReconocidoGuardaNoResuelto() {
            givenE14NotRegistered();
            givenDivipolExists(72, 1, 0, "00", 12345);
            givenMesaExists(12345, 30, 500L);

            consumer.onE14Processed(regularEvent("E14_UNKNOWN_X_72_001.pdf", "72", "001", "0", "00", "030"));

            var captor = ArgumentCaptor.forClass(E14NoResueltoJpaEntity.class);
            verify(noResueltoRepo).save(captor.capture());
            assertEquals("TIPO_NO_RECONOCIDO", captor.getValue().getMotivo());
            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
        }

        @Test
        void eventoRegularSinE14NameNoInvocaNada() {
            Map<String, Object> event = new HashMap<>();
            event.put("divipol", Map.of("codigoDepartamento", "72"));

            consumer.onE14Processed(event);

            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
            verify(noResueltoRepo, never()).save(any(E14NoResueltoJpaEntity.class));
        }

        @Test
        void eventoRegularSinDivipolNoInvocaNada() {
            Map<String, Object> event = new HashMap<>();
            event.put("e14Name", "E14_SEN_X_72_001.pdf");

            consumer.onE14Processed(event);

            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
            verify(noResueltoRepo, never()).save(any(E14NoResueltoJpaEntity.class));
        }
    }

    // ========================================================================
    // E-14 Partido: flujo completo Kafka → Service → Persistence
    // ========================================================================

    @Nested
    class FlujoPartidoE14 {

        @Test
        void eventoPartidoValidoPersisteConPartidoYTipo() {
            givenE14NotRegistered();
            givenDivipolExists(72, 6, 99, "11", 12345);
            givenMesaExists(12345, 1, 500L);

            consumer.onE14Processed(partidoEvent(
                    "pacto-historico", "E14_PH_SEN.pdf", "SENADO",
                    "72", "006", "99", "11", "001"));

            var captor = ArgumentCaptor.forClass(E14ResultadoJpaEntity.class);
            verify(resultadoRepo).save(captor.capture());
            var saved = captor.getValue();

            assertEquals("pacto-historico-E14_PH_SEN.pdf", saved.getE14Name());
            assertEquals("SENADO", saved.getTipo());
            assertEquals("pacto-historico", saved.getPartido());
            assertEquals(500L, saved.getMesaId());
            assertEquals("RECIBIDO", saved.getEstado());
            assertNotNull(saved.getRecibidoAt());
        }

        @Test
        void eventoPartidoCamaraPersisteCorrectamente() {
            givenE14NotRegistered();
            givenDivipolExists(5, 1, 1, "02", 8888);
            givenMesaExists(8888, 3, 150L);

            consumer.onE14Processed(partidoEvent(
                    "centro-democratico", "E14_CD_CAM.pdf", "CAMARA",
                    "05", "001", "1", "02", "003"));

            var captor = ArgumentCaptor.forClass(E14ResultadoJpaEntity.class);
            verify(resultadoRepo).save(captor.capture());
            var saved = captor.getValue();

            assertEquals("centro-democratico-E14_CD_CAM.pdf", saved.getE14Name());
            assertEquals("CAMARA", saved.getTipo());
            assertEquals("centro-democratico", saved.getPartido());
            assertEquals(150L, saved.getMesaId());
        }

        @Test
        void eventoPartidoDuplicadoNoGuardaDosVeces() {
            givenE14AlreadyRegistered("pacto-historico-E14_PH_SEN.pdf");

            consumer.onE14Processed(partidoEvent(
                    "pacto-historico", "E14_PH_SEN.pdf", "SENADO",
                    "72", "006", "99", "11", "001"));

            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
            verify(noResueltoRepo, never()).save(any(E14NoResueltoJpaEntity.class));
        }

        @Test
        void eventoPartidoConDivipolNoEncontradaGuardaNoResueltoConPartido() {
            givenE14NotRegistered();
            givenDivipolNotFound(72, 6, 99, "11");

            consumer.onE14Processed(partidoEvent(
                    "pacto-historico", "E14_PH_SEN.pdf", "SENADO",
                    "72", "006", "99", "11", "001"));

            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));

            var captor = ArgumentCaptor.forClass(E14NoResueltoJpaEntity.class);
            verify(noResueltoRepo).save(captor.capture());
            assertEquals("pacto-historico-E14_PH_SEN.pdf", captor.getValue().getE14Name());
            assertEquals("DIVIPOL_NO_ENCONTRADA", captor.getValue().getMotivo());
            assertEquals("pacto-historico", captor.getValue().getPartido());
        }

        @Test
        void eventoPartidoConMesaNoEncontradaGuardaNoResueltoConPartido() {
            givenE14NotRegistered();
            givenDivipolExists(72, 6, 99, "11", 12345);
            givenMesaNotFound(12345, 1);

            consumer.onE14Processed(partidoEvent(
                    "pacto-historico", "E14_PH_SEN.pdf", "SENADO",
                    "72", "006", "99", "11", "001"));

            var captor = ArgumentCaptor.forClass(E14NoResueltoJpaEntity.class);
            verify(noResueltoRepo).save(captor.capture());
            assertEquals("MESA_NO_ENCONTRADA", captor.getValue().getMotivo());
            assertEquals("pacto-historico", captor.getValue().getPartido());
        }

        @Test
        void eventoPartidoConTipoInvalidoGuardaNoResueltoConPartido() {
            givenE14NotRegistered();
            givenDivipolExists(72, 6, 99, "11", 12345);
            givenMesaExists(12345, 1, 500L);

            consumer.onE14Processed(partidoEvent(
                    "pacto-historico", "E14_PH.pdf", "INVALIDO",
                    "72", "006", "99", "11", "001"));

            var captor = ArgumentCaptor.forClass(E14NoResueltoJpaEntity.class);
            verify(noResueltoRepo).save(captor.capture());
            assertEquals("TIPO_NO_RECONOCIDO", captor.getValue().getMotivo());
            assertEquals("pacto-historico", captor.getValue().getPartido());
            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
        }

        @Test
        void eventoPartidoSinArchivoNoInvocaNada() {
            Map<String, Object> event = new HashMap<>();
            event.put("partido", "pacto-historico");
            event.put("tipo", "SENADO");
            event.put("divipol", Map.of("codigoDepartamento", "72"));

            consumer.onE14Processed(event);

            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
            verify(noResueltoRepo, never()).save(any(E14NoResueltoJpaEntity.class));
        }

        @Test
        void eventoPartidoSinTipoNoInvocaNada() {
            Map<String, Object> event = new HashMap<>();
            event.put("partido", "pacto-historico");
            event.put("archivo", "E14.pdf");
            event.put("divipol", Map.of("codigoDepartamento", "72"));

            consumer.onE14Processed(event);

            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
            verify(noResueltoRepo, never()).save(any(E14NoResueltoJpaEntity.class));
        }

        @Test
        void eventoPartidoSinDivipolNoInvocaNada() {
            Map<String, Object> event = new HashMap<>();
            event.put("partido", "pacto-historico");
            event.put("archivo", "E14.pdf");
            event.put("tipo", "SENADO");

            consumer.onE14Processed(event);

            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
            verify(noResueltoRepo, never()).save(any(E14NoResueltoJpaEntity.class));
        }
    }

    // ========================================================================
    // Flujos mixtos y escenarios de borde
    // ========================================================================

    @Nested
    class FlujosMixtosYBorde {

        @Test
        void eventoRegularYPartidoEnSecuenciaSePersistenIndependientemente() {
            givenE14NotRegistered();
            givenDivipolExists(72, 1, 0, "00", 12345);
            givenMesaExists(12345, 30, 500L);

            // Primero regular
            consumer.onE14Processed(regularEvent("E14_SEN_X_72_001.pdf", "72", "001", "0", "00", "030"));

            // Segundo partido (misma mesa, diferente nombre)
            givenDivipolExists(72, 1, 0, "00", 12345);
            givenMesaExists(12345, 30, 500L);
            consumer.onE14Processed(partidoEvent(
                    "pacto-historico", "E14_PH_SEN.pdf", "SENADO",
                    "72", "001", "0", "00", "030"));

            var captor = ArgumentCaptor.forClass(E14ResultadoJpaEntity.class);
            verify(resultadoRepo, times(2)).save(captor.capture());

            var first = captor.getAllValues().get(0);
            assertNull(first.getPartido());
            assertEquals("SENADO", first.getTipo());

            var second = captor.getAllValues().get(1);
            assertEquals("pacto-historico", second.getPartido());
            assertEquals("SENADO", second.getTipo());
        }

        @Test
        void dosPartidosDiferentesMismaMesaSePersistenAmbos() {
            givenE14NotRegistered();
            givenDivipolExists(72, 1, 0, "00", 12345);
            givenMesaExists(12345, 30, 500L);

            consumer.onE14Processed(partidoEvent(
                    "pacto-historico", "E14_PH.pdf", "SENADO",
                    "72", "001", "0", "00", "030"));

            consumer.onE14Processed(partidoEvent(
                    "centro-democratico", "E14_CD.pdf", "SENADO",
                    "72", "001", "0", "00", "030"));

            var captor = ArgumentCaptor.forClass(E14ResultadoJpaEntity.class);
            verify(resultadoRepo, times(2)).save(captor.capture());

            assertEquals("pacto-historico", captor.getAllValues().get(0).getPartido());
            assertEquals("centro-democratico", captor.getAllValues().get(1).getPartido());
        }

        @Test
        void eventoConCamposDivipolFaltantesUsaDefaults() {
            givenE14NotRegistered();
            // Con campos faltantes, buildDivipolCode usa defaults: codMipio="000", zona="", puesto="", mesa=""
            // Eso se traduce a ints: codMipio=0, zona=0, puesto="", mesa=0
            givenDivipolExists(72, 0, 0, "", 5555);
            givenMesaExists(5555, 0, 100L);

            Map<String, Object> event = new HashMap<>();
            event.put("e14Name", "E14_SEN_X_72_001.pdf");
            event.put("divipol", Map.of("codigoDepartamento", "72"));

            consumer.onE14Processed(event);

            var captor = ArgumentCaptor.forClass(E14ResultadoJpaEntity.class);
            verify(resultadoRepo).save(captor.capture());
            assertEquals("E14_SEN_X_72_001.pdf", captor.getValue().getE14Name());
        }

        @Test
        void eventoVacioNoLanzaExcepcion() {
            Map<String, Object> event = new HashMap<>();

            assertDoesNotThrow(() -> consumer.onE14Processed(event));

            verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
            verify(noResueltoRepo, never()).save(any(E14NoResueltoJpaEntity.class));
        }

        @Test
        void eventoNullEnCampoPartidoSeTrataComoRegular() {
            givenE14NotRegistered();
            givenDivipolExists(72, 1, 0, "00", 12345);
            givenMesaExists(12345, 30, 500L);

            Map<String, Object> event = new HashMap<>();
            event.put("partido", null); // explícitamente null
            event.put("e14Name", "E14_SEN_X_72_001.pdf");
            event.put("divipol", Map.of(
                    "codigoDepartamento", "72",
                    "codigoMunicipio", "001",
                    "zona", "0",
                    "puesto", "00",
                    "mesa", "030"
            ));

            consumer.onE14Processed(event);

            var captor = ArgumentCaptor.forClass(E14ResultadoJpaEntity.class);
            verify(resultadoRepo).save(captor.capture());
            assertNull(captor.getValue().getPartido());
            assertEquals("SENADO", captor.getValue().getTipo());
        }

        @Test
        void nombreE14SinteticoPartidoEsIdempotente() {
            // Primer envío: se guarda
            givenE14NotRegistered();
            givenDivipolExists(72, 6, 99, "11", 12345);
            givenMesaExists(12345, 1, 500L);

            consumer.onE14Processed(partidoEvent(
                    "pacto-historico", "E14_PH_SEN.pdf", "SENADO",
                    "72", "006", "99", "11", "001"));

            verify(resultadoRepo, times(1)).save(any(E14ResultadoJpaEntity.class));

            // Segundo envío: el mismo e14Name sintético ya existe
            givenE14AlreadyRegistered("pacto-historico-E14_PH_SEN.pdf");

            consumer.onE14Processed(partidoEvent(
                    "pacto-historico", "E14_PH_SEN.pdf", "SENADO",
                    "72", "006", "99", "11", "001"));

            // Sigue siendo solo 1 invocación (la primera)
            verify(resultadoRepo, times(1)).save(any(E14ResultadoJpaEntity.class));
        }

        @Test
        void falloEnPersistenciaRegularNoPropagaExcepcion() {
            givenE14NotRegistered();
            givenDivipolExists(72, 1, 0, "00", 12345);
            givenMesaExists(12345, 30, 500L);
            doThrow(new RuntimeException("DB error")).when(resultadoRepo).save(any(E14ResultadoJpaEntity.class));

            // El consumer captura la excepción internamente
            assertDoesNotThrow(() ->
                    consumer.onE14Processed(regularEvent("E14_SEN_X_72_001.pdf", "72", "001", "0", "00", "030")));
        }

        @Test
        void falloEnPersistenciaPartidoNoPropagaExcepcion() {
            givenE14NotRegistered();
            givenDivipolExists(72, 6, 99, "11", 12345);
            givenMesaExists(12345, 1, 500L);
            doThrow(new RuntimeException("DB error")).when(resultadoRepo).save(any(E14ResultadoJpaEntity.class));

            assertDoesNotThrow(() ->
                    consumer.onE14Processed(partidoEvent(
                            "pacto-historico", "E14_PH.pdf", "SENADO",
                            "72", "006", "99", "11", "001")));
        }
    }
}
