package com.tyse.e14_hub.infrastructure.adapter.persistence;

import com.tyse.e14_hub.domain.model.DivipolCode;
import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.E14NoResueltoJpaEntity;
import com.tyse.e14_hub.infrastructure.adapter.persistence.entity.E14ResultadoJpaEntity;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.DivipolJpaRepository;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.E14NoResueltoJpaRepository;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.E14ResultadoJpaRepository;
import com.tyse.e14_hub.infrastructure.adapter.persistence.repository.MesaVotacionJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JpaE14ResultadoPersistenceAdapterTest {

    @Mock private E14ResultadoJpaRepository resultadoRepo;
    @Mock private E14NoResueltoJpaRepository noResueltoRepo;
    @Mock private DivipolJpaRepository divipolRepo;
    @Mock private MesaVotacionJpaRepository mesaRepo;

    private JpaE14ResultadoPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new JpaE14ResultadoPersistenceAdapter(resultadoRepo, noResueltoRepo, divipolRepo, mesaRepo);
    }

    @Test
    void saveReturnsFalseAndSavesUnresolvedWhenDivipolNotFound() {
        var divipol = new DivipolCode("72", "001", "0", "00", "030");
        when(divipolRepo.findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(72, 1, 0, "00"))
                .thenReturn(Optional.empty());

        boolean result = adapter.save("E14_SEN_X_72_001.pdf", divipol);

        assertFalse(result);
        var captor = ArgumentCaptor.forClass(E14NoResueltoJpaEntity.class);
        verify(noResueltoRepo).save(captor.capture());
        assertEquals("E14_SEN_X_72_001.pdf", captor.getValue().getE14Name());
        assertEquals("DIVIPOL_NO_ENCONTRADA", captor.getValue().getMotivo());
        assertEquals("72", captor.getValue().getCodDepto());
        verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
    }

    @Test
    void saveReturnsFalseAndSavesUnresolvedWhenMesaNotFound() {
        var divipol = new DivipolCode("72", "001", "0", "00", "030");
        var divipolEntity = mock(com.tyse.e14_hub.infrastructure.adapter.persistence.entity.DivipolJpaEntity.class);
        when(divipolEntity.getIdDivipol()).thenReturn(12345);
        when(divipolRepo.findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(72, 1, 0, "00"))
                .thenReturn(Optional.of(divipolEntity));
        when(mesaRepo.findByPuestoIdAndNumeroMesa(12345, 30))
                .thenReturn(Optional.empty());

        boolean result = adapter.save("E14_SEN_X_72_001.pdf", divipol);

        assertFalse(result);
        var captor = ArgumentCaptor.forClass(E14NoResueltoJpaEntity.class);
        verify(noResueltoRepo).save(captor.capture());
        assertEquals("MESA_NO_ENCONTRADA", captor.getValue().getMotivo());
        verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
    }

    @Test
    void saveReturnsFalseAndSavesUnresolvedWhenTipoNotRecognized() {
        var divipol = new DivipolCode("72", "001", "0", "00", "030");
        var divipolEntity = mock(com.tyse.e14_hub.infrastructure.adapter.persistence.entity.DivipolJpaEntity.class);
        when(divipolEntity.getIdDivipol()).thenReturn(12345);
        when(divipolRepo.findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(72, 1, 0, "00"))
                .thenReturn(Optional.of(divipolEntity));
        var mesaEntity = mock(com.tyse.e14_hub.infrastructure.adapter.persistence.entity.MesaVotacionJpaEntity.class);
        when(mesaRepo.findByPuestoIdAndNumeroMesa(12345, 30))
                .thenReturn(Optional.of(mesaEntity));

        // nombre sin _SEN_, _CAM_, _PRE_ → tipo no reconocido
        boolean result = adapter.save("E14_UNKNOWN_X_72_001.pdf", divipol);

        assertFalse(result);
        var captor = ArgumentCaptor.forClass(E14NoResueltoJpaEntity.class);
        verify(noResueltoRepo).save(captor.capture());
        assertEquals("TIPO_NO_RECONOCIDO", captor.getValue().getMotivo());
        verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
    }

    @Test
    void saveReturnsTrueAndPersistsResultadoWhenAllValid() {
        var divipol = new DivipolCode("72", "001", "0", "00", "030");
        var divipolEntity = mock(com.tyse.e14_hub.infrastructure.adapter.persistence.entity.DivipolJpaEntity.class);
        when(divipolEntity.getIdDivipol()).thenReturn(12345);
        when(divipolRepo.findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(72, 1, 0, "00"))
                .thenReturn(Optional.of(divipolEntity));
        var mesaEntity = mock(com.tyse.e14_hub.infrastructure.adapter.persistence.entity.MesaVotacionJpaEntity.class);
        when(mesaEntity.getId()).thenReturn(100L);
        when(mesaRepo.findByPuestoIdAndNumeroMesa(12345, 30))
                .thenReturn(Optional.of(mesaEntity));

        boolean result = adapter.save("E14_SEN_X_72_001.pdf", divipol);

        assertTrue(result);
        var captor = ArgumentCaptor.forClass(E14ResultadoJpaEntity.class);
        verify(resultadoRepo).save(captor.capture());
        assertEquals("E14_SEN_X_72_001.pdf", captor.getValue().getE14Name());
        assertEquals("SENADO", captor.getValue().getTipo());
        assertEquals(100L, captor.getValue().getMesaId());
        verify(noResueltoRepo, never()).save(any(E14NoResueltoJpaEntity.class));
    }

    // ========== savePartido ==========

    @Test
    void savePartidoReturnsTrueAndPersistsWithPartido() {
        var divipol = new DivipolCode("72", "001", "0", "00", "030");
        var divipolEntity = mock(com.tyse.e14_hub.infrastructure.adapter.persistence.entity.DivipolJpaEntity.class);
        when(divipolEntity.getIdDivipol()).thenReturn(12345);
        when(divipolRepo.findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(72, 1, 0, "00"))
                .thenReturn(Optional.of(divipolEntity));
        var mesaEntity = mock(com.tyse.e14_hub.infrastructure.adapter.persistence.entity.MesaVotacionJpaEntity.class);
        when(mesaEntity.getId()).thenReturn(100L);
        when(mesaRepo.findByPuestoIdAndNumeroMesa(12345, 30))
                .thenReturn(Optional.of(mesaEntity));

        boolean result = adapter.savePartido("pacto-historico-E14.pdf", "pacto-historico", "SENADO", divipol);

        assertTrue(result);
        var captor = ArgumentCaptor.forClass(E14ResultadoJpaEntity.class);
        verify(resultadoRepo).save(captor.capture());
        assertEquals("pacto-historico-E14.pdf", captor.getValue().getE14Name());
        assertEquals("SENADO", captor.getValue().getTipo());
        assertEquals("pacto-historico", captor.getValue().getPartido());
        assertEquals(100L, captor.getValue().getMesaId());
    }

    @Test
    void savePartidoReturnsFalseWhenDivipolNotFound() {
        var divipol = new DivipolCode("72", "001", "0", "00", "030");
        when(divipolRepo.findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(72, 1, 0, "00"))
                .thenReturn(Optional.empty());

        boolean result = adapter.savePartido("partido-E14.pdf", "partido-x", "SENADO", divipol);

        assertFalse(result);
        var captor = ArgumentCaptor.forClass(E14NoResueltoJpaEntity.class);
        verify(noResueltoRepo).save(captor.capture());
        assertEquals("DIVIPOL_NO_ENCONTRADA", captor.getValue().getMotivo());
        assertEquals("partido-x", captor.getValue().getPartido());
        verify(resultadoRepo, never()).save(any(E14ResultadoJpaEntity.class));
    }

    @Test
    void savePartidoReturnsFalseWhenTipoInvalido() {
        var divipol = new DivipolCode("72", "001", "0", "00", "030");
        var divipolEntity = mock(com.tyse.e14_hub.infrastructure.adapter.persistence.entity.DivipolJpaEntity.class);
        when(divipolEntity.getIdDivipol()).thenReturn(12345);
        when(divipolRepo.findByCodDeptoAndCodMipioAndCodZonaAndCodPuesto(72, 1, 0, "00"))
                .thenReturn(Optional.of(divipolEntity));
        var mesaEntity = mock(com.tyse.e14_hub.infrastructure.adapter.persistence.entity.MesaVotacionJpaEntity.class);
        when(mesaRepo.findByPuestoIdAndNumeroMesa(12345, 30))
                .thenReturn(Optional.of(mesaEntity));

        boolean result = adapter.savePartido("partido-E14.pdf", "partido-x", "INVALIDO", divipol);

        assertFalse(result);
        var captor = ArgumentCaptor.forClass(E14NoResueltoJpaEntity.class);
        verify(noResueltoRepo).save(captor.capture());
        assertEquals("TIPO_NO_RECONOCIDO", captor.getValue().getMotivo());
        assertEquals("partido-x", captor.getValue().getPartido());
    }
}
