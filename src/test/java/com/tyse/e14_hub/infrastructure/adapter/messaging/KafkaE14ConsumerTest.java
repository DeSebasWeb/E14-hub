package com.tyse.e14_hub.infrastructure.adapter.messaging;

import com.tyse.e14_hub.application.port.input.RegisterE14UseCase;
import com.tyse.e14_hub.domain.model.DivipolCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaE14ConsumerTest {

    @Mock private RegisterE14UseCase useCase;

    private KafkaE14Consumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new KafkaE14Consumer(useCase);
    }

    @Test
    void shouldDeserializeEventAndCallUseCase() {
        Map<String, Object> event = buildValidEvent();

        consumer.onE14Processed(event);

        var nameCaptor = ArgumentCaptor.forClass(String.class);
        var divipolCaptor = ArgumentCaptor.forClass(DivipolCode.class);
        verify(useCase).registerE14(nameCaptor.capture(), divipolCaptor.capture());

        assertEquals("E14_SEN_X_72_001.pdf", nameCaptor.getValue());
        var divipol = divipolCaptor.getValue();
        assertEquals("72", divipol.codigoDepartamento());
        assertEquals("006", divipol.codigoMunicipio());
        assertEquals("99", divipol.zona());
        assertEquals("11", divipol.puesto());
        assertEquals("001", divipol.mesa());
    }

    @Test
    void shouldHandleMissingE14Name() {
        Map<String, Object> event = new HashMap<>();
        event.put("divipol", Map.of("codigoDepartamento", "72"));

        consumer.onE14Processed(event);

        verify(useCase, never()).registerE14(any(), any());
    }

    @Test
    void shouldHandleMissingDivipol() {
        Map<String, Object> event = new HashMap<>();
        event.put("e14Name", "E14_SEN_X_72_001.pdf");

        consumer.onE14Processed(event);

        verify(useCase, never()).registerE14(any(), any());
    }

    @Test
    void shouldHandleMissingDivipolFields() {
        Map<String, Object> event = new HashMap<>();
        event.put("e14Name", "E14_SEN_X_72_001.pdf");
        event.put("divipol", Map.of("codigoDepartamento", "72"));

        consumer.onE14Processed(event);

        var divipolCaptor = ArgumentCaptor.forClass(DivipolCode.class);
        verify(useCase).registerE14(eq("E14_SEN_X_72_001.pdf"), divipolCaptor.capture());

        assertEquals("72", divipolCaptor.getValue().codigoDepartamento());
        assertEquals("000", divipolCaptor.getValue().codigoMunicipio());
    }

    // ========== E-14 Partido ==========

    @Test
    void shouldDeserializePartidoEventAndCallUseCase() {
        Map<String, Object> event = buildValidPartidoEvent();

        consumer.onE14Processed(event);

        var partidoCaptor = ArgumentCaptor.forClass(String.class);
        var archivoCaptor = ArgumentCaptor.forClass(String.class);
        var tipoCaptor = ArgumentCaptor.forClass(String.class);
        var divipolCaptor = ArgumentCaptor.forClass(DivipolCode.class);

        verify(useCase).registerPartidoE14(
                partidoCaptor.capture(), archivoCaptor.capture(),
                tipoCaptor.capture(), divipolCaptor.capture());

        assertEquals("pacto-historico", partidoCaptor.getValue());
        assertEquals("E14_PH_SEN.pdf", archivoCaptor.getValue());
        assertEquals("SENADO", tipoCaptor.getValue());
        assertEquals("72", divipolCaptor.getValue().codigoDepartamento());
        assertEquals("006", divipolCaptor.getValue().codigoMunicipio());

        verify(useCase, never()).registerE14(any(), any());
    }

    @Test
    void shouldHandleMissingArchivoInPartidoEvent() {
        Map<String, Object> event = new HashMap<>();
        event.put("partido", "pacto-historico");
        event.put("tipo", "SENADO");
        event.put("divipol", Map.of("codigoDepartamento", "72"));

        consumer.onE14Processed(event);

        verify(useCase, never()).registerPartidoE14(any(), any(), any(), any());
        verify(useCase, never()).registerE14(any(), any());
    }

    @Test
    void shouldHandleMissingTipoInPartidoEvent() {
        Map<String, Object> event = new HashMap<>();
        event.put("partido", "pacto-historico");
        event.put("archivo", "E14.pdf");
        event.put("divipol", Map.of("codigoDepartamento", "72"));

        consumer.onE14Processed(event);

        verify(useCase, never()).registerPartidoE14(any(), any(), any(), any());
    }

    // ========== Helpers ==========

    private static Map<String, Object> buildValidEvent() {
        Map<String, Object> event = new HashMap<>();
        event.put("e14Name", "E14_SEN_X_72_001.pdf");
        event.put("divipol", Map.of(
                "codigoDepartamento", "72",
                "codigoMunicipio", "006",
                "zona", "99",
                "puesto", "11",
                "mesa", "001"
        ));
        return event;
    }

    private static Map<String, Object> buildValidPartidoEvent() {
        Map<String, Object> event = new HashMap<>();
        event.put("partido", "pacto-historico");
        event.put("archivo", "E14_PH_SEN.pdf");
        event.put("tipo", "SENADO");
        event.put("divipol", Map.of(
                "codigoDepartamento", "72",
                "codigoMunicipio", "006",
                "zona", "99",
                "puesto", "11",
                "mesa", "001"
        ));
        return event;
    }
}
