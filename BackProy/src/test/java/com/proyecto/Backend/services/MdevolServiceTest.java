package com.proyecto.Backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.proyecto.Backend.models.Ddevol;
import com.proyecto.Backend.models.Dprestamo;
import com.proyecto.Backend.models.EjemplaresModel;
import com.proyecto.Backend.models.MdevolModel;
import com.proyecto.Backend.models.MprestamoModel;
import com.proyecto.Backend.repository.DdevolRepo;
import com.proyecto.Backend.repository.DprestamoRepo;
import com.proyecto.Backend.repository.EjemplaresRepo;
import com.proyecto.Backend.repository.MdevolRepo;
import com.proyecto.Backend.repository.MprestamoRepo;
import com.proyecto.Backend.repository.UsuariosRepo;

class MdevolServiceTest {

    private MdevolService service;
    private MdevolRepo devolucionRepo;
    private DdevolRepo detalleDevolucionRepo;
    private DprestamoRepo detallePrestamoRepo;
    private EjemplaresRepo ejemplarRepo;

    @BeforeEach
    void setUp() {
        service = new MdevolService();
        devolucionRepo = mock(MdevolRepo.class);
        detalleDevolucionRepo = mock(DdevolRepo.class);
        detallePrestamoRepo = mock(DprestamoRepo.class);
        ejemplarRepo = mock(EjemplaresRepo.class);
        ReflectionTestUtils.setField(service, "mdevolRepo", devolucionRepo);
        ReflectionTestUtils.setField(service, "ddevolRepo", detalleDevolucionRepo);
        ReflectionTestUtils.setField(service, "dprestamoRepo", detallePrestamoRepo);
        ReflectionTestUtils.setField(service, "ejemplaresRepo", ejemplarRepo);
        ReflectionTestUtils.setField(service, "mprestamoRepo", mock(MprestamoRepo.class));
        ReflectionTestUtils.setField(service, "usuariosRepo", mock(UsuariosRepo.class));
    }

    @Test
    void annulReturnLogicallyAndMakeTheCopyPendingAgain() {
        MprestamoModel prestamo = new MprestamoModel();
        prestamo.setCodp(12);
        prestamo.setEstado(1);
        MdevolModel devolucion = new MdevolModel();
        devolucion.setCodd(8);
        devolucion.setEstado(1);
        devolucion.setMprestamo(prestamo);
        EjemplaresModel ejemplar = new EjemplaresModel();
        ejemplar.setCodinv(31);
        ejemplar.setDisponible(1);
        Ddevol detalleDevolucion = new Ddevol();
        detalleDevolucion.setEjemplar(ejemplar);
        Dprestamo detallePrestamo = new Dprestamo();
        detallePrestamo.setEstado(0);
        detallePrestamo.setEjemplar(ejemplar);

        when(devolucionRepo.findByCoddAndUsuario_Username(8, "operador"))
                .thenReturn(Optional.of(devolucion));
        when(detalleDevolucionRepo.findByMdevol_Codd(8)).thenReturn(List.of(detalleDevolucion));
        when(detallePrestamoRepo.findByMprestamo_CodpAndEjemplar_CodinvAndEstado(12, 31, 0))
                .thenReturn(Optional.of(detallePrestamo));
        when(ejemplarRepo.findByIdForUpdate(31)).thenReturn(Optional.of(ejemplar));
        when(devolucionRepo.save(devolucion)).thenReturn(devolucion);

        service.anularDevolucion(8, "operador");

        assertEquals(0, devolucion.getEstado());
        assertEquals(0, ejemplar.getDisponible());
        assertEquals(1, detallePrestamo.getEstado());
        verify(ejemplarRepo).save(ejemplar);
        verify(detallePrestamoRepo).save(detallePrestamo);
    }
}
