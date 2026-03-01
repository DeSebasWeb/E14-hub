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
}
