package com.proyecto.Backend.services;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.proyecto.Backend.models.ProcesosModel;
import com.proyecto.Backend.repository.ProcesosRepo;

class ProcesosServiceTest {

    @Test
    void returnsProcessesFromRepository() {
        ProcesosRepo procesosRepo = mock(ProcesosRepo.class);
        List<ProcesosModel> processes = List.of();
        when(procesosRepo.findAll()).thenReturn(processes);
        ProcesosService service = new ProcesosService(procesosRepo);

        assertSame(processes, service.get());
        verify(procesosRepo).findAll();
    }
}
