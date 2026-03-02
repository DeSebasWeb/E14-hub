package com.tyse.e14_hub.application.service;

import com.tyse.e14_hub.application.port.output.E14ResultadoPersistencePort;
import com.tyse.e14_hub.domain.model.DivipolCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterE14ServiceTest {

    @Mock private E14ResultadoPersistencePort persistence;

    private RegisterE14Service service;

    @BeforeEach
    void setUp() {
        service = new RegisterE14Service(persistence);
    }

    @Test
    void shouldRegisterE14Successfully() {
        var divipol = new DivipolCode("72", "006", "99", "11", "001");
        when(persistence.existsByE14Name("E14_SEN_X_72_001.pdf")).thenReturn(false);
        when(persistence.save("E14_SEN_X_72_001.pdf", divipol)).thenReturn(true);

        service.registerE14("E14_SEN_X_72_001.pdf", divipol);

        verify(persistence).save("E14_SEN_X_72_001.pdf", divipol);
    }

    @Test
    void shouldSkipDuplicateE14() {
        var divipol = new DivipolCode("72", "006", "99", "11", "001");
        when(persistence.existsByE14Name("E14_SEN_X_72_001.pdf")).thenReturn(true);

        service.registerE14("E14_SEN_X_72_001.pdf", divipol);

        verify(persistence, never()).save(any(), any());
    }

    @Test
    void shouldRegisterMultipleDistinctE14s() {
        var divipol1 = new DivipolCode("72", "006", "99", "11", "001");
        var divipol2 = new DivipolCode("72", "006", "99", "11", "002");
        when(persistence.existsByE14Name(any())).thenReturn(false);

        service.registerE14("E14_SEN_X_72_001.pdf", divipol1);
        service.registerE14("E14_SEN_X_72_002.pdf", divipol2);

        verify(persistence, times(2)).save(any(), any());
    }

    // ========== E-14 Partido ==========

    @Test
    void shouldRegisterPartidoE14Successfully() {
        var divipol = new DivipolCode("72", "006", "99", "11", "001");
        when(persistence.existsByE14Name("pacto-historico-E14_PH.pdf")).thenReturn(false);
        when(persistence.savePartido("pacto-historico-E14_PH.pdf", "pacto-historico", "SENADO", divipol))
                .thenReturn(true);

        service.registerPartidoE14("pacto-historico", "E14_PH.pdf", "SENADO", divipol);

        verify(persistence).savePartido("pacto-historico-E14_PH.pdf", "pacto-historico", "SENADO", divipol);
    }

    @Test
    void shouldSkipDuplicatePartidoE14() {
        var divipol = new DivipolCode("72", "006", "99", "11", "001");
        when(persistence.existsByE14Name("pacto-historico-E14_PH.pdf")).thenReturn(true);

        service.registerPartidoE14("pacto-historico", "E14_PH.pdf", "SENADO", divipol);

        verify(persistence, never()).savePartido(any(), any(), any(), any());
    }

    @Test
    void shouldBuildCorrectE14NameForPartido() {
        var divipol = new DivipolCode("05", "001", "01", "02", "003");
        when(persistence.existsByE14Name("centro-democratico-archivo.pdf")).thenReturn(false);

        service.registerPartidoE14("centro-democratico", "archivo.pdf", "CAMARA", divipol);

        verify(persistence).savePartido(eq("centro-democratico-archivo.pdf"), eq("centro-democratico"),
                eq("CAMARA"), eq(divipol));
    }
}
