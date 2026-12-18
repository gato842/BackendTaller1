package com.proyecto.Backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.proyecto.Backend.models.EjemplaresModel;
import com.proyecto.Backend.repository.EjemplaresRepo;

class EjemplaresServiceTest {

    private EjemplaresService service;
    private EjemplaresRepo repository;

    @BeforeEach
    void setUp() {
        service = new EjemplaresService();
        repository = mock(EjemplaresRepo.class);
        ReflectionTestUtils.setField(service, "ejemplaresRepo", repository);
    }

    @Test
    void deleteMarksAvailableCopyInactiveWithoutDeletingIt() {
        EjemplaresModel ejemplar = new EjemplaresModel();
        ejemplar.setEstado(1);
        ejemplar.setDisponible(1);
        when(repository.findById(5)).thenReturn(Optional.of(ejemplar));

        service.deleteEjemplaresRepo(5);

        assertEquals(0, ejemplar.getEstado());
        verify(repository).save(ejemplar);
        verify(repository, never()).deleteById(5);
    }

    @Test
    void refusesToDeactivateLoanedCopy() {
        EjemplaresModel ejemplar = new EjemplaresModel();
        ejemplar.setDisponible(0);
        when(repository.findById(5)).thenReturn(Optional.of(ejemplar));

        assertThrows(IllegalStateException.class, () -> service.deleteEjemplaresRepo(5));

        verify(repository, never()).save(ejemplar);
        verify(repository, never()).deleteById(5);
    }
}
