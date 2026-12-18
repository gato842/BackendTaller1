package com.proyecto.Backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.proyecto.Backend.models.MprestamoModel;
import com.proyecto.Backend.models.Dprestamo;
import com.proyecto.Backend.models.EjemplaresModel;
import com.proyecto.Backend.models.Dto.PrestamoResponseDTO;
import com.proyecto.Backend.repository.DprestamoRepo;
import com.proyecto.Backend.repository.EjemplaresRepo;
import com.proyecto.Backend.repository.MprestamoRepo;

class MprestamoServiceTest {

    private MprestamoService service;
    private MprestamoRepo repository;
    private DprestamoRepo detalleRepo;
    private EjemplaresRepo ejemplarRepo;

    @BeforeEach
    void setUp() {
        service = new MprestamoService();
        repository = mock(MprestamoRepo.class);
        detalleRepo = mock(DprestamoRepo.class);
        ejemplarRepo = mock(EjemplaresRepo.class);
        ReflectionTestUtils.setField(service, "mprestamoRepo", repository);
        ReflectionTestUtils.setField(service, "dprestamoRepo", detalleRepo);
        ReflectionTestUtils.setField(service, "ejemplaresRepo", ejemplarRepo);
    }

    @Test
    void listsOnlyLoansBelongingToAuthenticatedLogin() {
        MprestamoModel loan = new MprestamoModel();
        loan.setCodp(14);
        List<MprestamoModel> loans = List.of(loan);
        when(repository.findByUsuario_Username("operador")).thenReturn(loans);

        List<PrestamoResponseDTO> result = service.getMprestamoRepo("operador");

        assertEquals(1, result.size());
        assertEquals(14, result.get(0).codp());
        verify(repository).findByUsuario_Username("operador");
    }

    @Test
    void annulReleasesPendingCopiesAndKeepsTheLoanRecord() {
        MprestamoModel prestamo = new MprestamoModel();
        prestamo.setCodp(14);
        prestamo.setEstado(1);
        EjemplaresModel ejemplar = new EjemplaresModel();
        ejemplar.setCodinv(32);
        ejemplar.setEstado(1);
        ejemplar.setDisponible(0);
        Dprestamo detalle = new Dprestamo();
        detalle.setEstado(1);
        detalle.setEjemplar(ejemplar);

        when(repository.findByCodpAndUsuario_Username(14, "operador"))
                .thenReturn(java.util.Optional.of(prestamo));
        when(detalleRepo.findByMprestamo_CodpAndEstado(14, 1)).thenReturn(List.of(detalle));
        when(ejemplarRepo.findByIdForUpdate(32)).thenReturn(java.util.Optional.of(ejemplar));
        when(repository.save(prestamo)).thenReturn(prestamo);

        PrestamoResponseDTO anulada = service.anularPrestamo(14, "operador");

        assertEquals(14, anulada.codp());
        assertEquals(0, anulada.estado());
        assertEquals(0, prestamo.getEstado());
        assertEquals(1, ejemplar.getDisponible());
        assertEquals(0, detalle.getEstado());
        verify(ejemplarRepo).save(ejemplar);
        verify(detalleRepo).save(detalle);
        verify(repository).save(prestamo);
    }
}
