package com.proyecto.Backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.models.TipoTex;
import com.proyecto.Backend.models.TiposModel;
import com.proyecto.Backend.models.TextosModel;
import com.proyecto.Backend.models.Dto.TextoTipoResponseDTO;
import com.proyecto.Backend.repository.TextosRepo;
import com.proyecto.Backend.repository.TipoTexRepo;
import com.proyecto.Backend.repository.TiposRepo;

class TextoTiposServiceTest {

    private TextosService service;
    private TextosRepo textosRepo;
    private TipoTexRepo tipoTexRepo;
    private TiposRepo tiposRepo;

    @BeforeEach
    void setUp() {
        service = new TextosService();
        textosRepo = mock(TextosRepo.class);
        tipoTexRepo = mock(TipoTexRepo.class);
        tiposRepo = mock(TiposRepo.class);
        ReflectionTestUtils.setField(service, "textosRepo", textosRepo);
        ReflectionTestUtils.setField(service, "tipoTexRepo", tipoTexRepo);
        ReflectionTestUtils.setField(service, "tiposRepo", tiposRepo);
    }

    @Test
    void addsTypeAssociationAndReturnsItsPublicFields() {
        TextosModel texto = activeText(10);
        TiposModel tipo = activeType(3, "Libro impreso", 0);
        when(textosRepo.findById(10)).thenReturn(Optional.of(texto));
        when(tiposRepo.findById(3)).thenReturn(Optional.of(tipo));
        when(tipoTexRepo.findByCodt_CodtAndCodtipo_Codtipo(10, 3)).thenReturn(Optional.empty());
        when(tipoTexRepo.save(any(TipoTex.class))).thenAnswer(invocation -> {
            TipoTex relation = invocation.getArgument(0);
            relation.setCodtx(20);
            return relation;
        });

        TextoTipoResponseDTO result = service.addTipoTexto(10, 3);

        assertEquals(20, result.codtx());
        assertEquals(3, result.codtipo());
        assertEquals("Libro impreso", result.nombre());
        assertEquals(0, result.sw());
        assertEquals(false, result.documentoDisponible());
    }

    @Test
    void replacesAssociationsAndPreservesRequestedTypes() {
        TextosModel texto = activeText(10);
        TipoTex existing = relation(1, activeType(1, "Antiguo", 0), null);
        TiposModel requested = activeType(2, "Nuevo", 0);
        when(textosRepo.findById(10)).thenReturn(Optional.of(texto));
        when(tiposRepo.findAllById(List.of(2))).thenReturn(List.of(requested));
        when(tipoTexRepo.findByCodt_Codt(10)).thenReturn(List.of(existing));
        when(tipoTexRepo.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        List<TextoTipoResponseDTO> result = service.replaceTiposTexto(10, List.of(2));

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).codtipo());
        verify(tipoTexRepo).deleteAll(List.of(existing));
        verify(tipoTexRepo).saveAll(anyList());
    }

    @Test
    void refusesToRemoveAssociationThatHasDigitalDocument() {
        TextosModel texto = activeText(10);
        TipoTex existing = relation(1, activeType(1, "PDF", 1), "document.pdf");
        when(textosRepo.findById(10)).thenReturn(Optional.of(texto));
        when(tipoTexRepo.findByCodt_Codt(10)).thenReturn(List.of(existing));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.replaceTiposTexto(10, List.of()));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(tipoTexRepo, never()).deleteAll(anyList());
    }

    private TextosModel activeText(Integer codt) {
        TextosModel texto = new TextosModel();
        texto.setCodt(codt);
        texto.setEstado(1);
        return texto;
    }

    private TiposModel activeType(Integer codtipo, String nombre, Integer sw) {
        TiposModel tipo = new TiposModel();
        tipo.setCodtipo(codtipo);
        tipo.setNombre(nombre);
        tipo.setEstado(1);
        tipo.setSw(sw);
        return tipo;
    }

    private TipoTex relation(Integer codtx, TiposModel tipo, String document) {
        TipoTex relation = new TipoTex();
        relation.setCodtx(codtx);
        relation.setCodtipo(tipo);
        relation.setDocum(document);
        return relation;
    }
}
