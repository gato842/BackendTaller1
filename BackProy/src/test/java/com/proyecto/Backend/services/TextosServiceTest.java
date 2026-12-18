package com.proyecto.Backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.proyecto.Backend.models.EjemplaresModel;
import com.proyecto.Backend.models.TextosModel;
import com.proyecto.Backend.repository.TextosRepo;

class TextosServiceTest {

    private TextosService service;
    private TextosRepo repository;

    @BeforeEach
    void setUp() {
        service = new TextosService();
        repository = mock(TextosRepo.class);
        ReflectionTestUtils.setField(service, "textosRepo", repository);
        ReflectionTestUtils.setField(service, "tipoTexRepo", mock(com.proyecto.Backend.repository.TipoTexRepo.class));
        ReflectionTestUtils.setField(service, "tiposRepo", mock(com.proyecto.Backend.repository.TiposRepo.class));
    }

    @Test
    void deleteTextosMarksTheRecordInactiveWithoutDeletingIt() {
        TextosModel texto = new TextosModel();
        when(repository.findById(1)).thenReturn(Optional.of(texto));

        service.deleteTextos(1);

        assertEquals(0, texto.getEstado());
        verify(repository).save(texto);
        verify(repository, never()).deleteById(1);
    }

    @Test
    void refusesToDeactivateTextWithALoanedCopy() {
        TextosModel texto = new TextosModel();
        EjemplaresModel ejemplar = new EjemplaresModel();
        ejemplar.setEstado(1);
        ejemplar.setDisponible(0);
        texto.setEjemplares(List.of(ejemplar));
        when(repository.findById(1)).thenReturn(Optional.of(texto));

        assertThrows(IllegalStateException.class, () -> service.deleteTextos(1));

        verify(repository, never()).save(texto);
        verify(repository, never()).deleteById(1);
    }
}
