package com.proyecto.Backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.models.AreaModel;
import com.proyecto.Backend.repository.AreaRepo;

class AreasServiceTest {

    private AreasService areasService;
    private AreaRepo areaRepo;

    @BeforeEach
    void setUp() {
        areasService = new AreasService();
        areaRepo = mock(AreaRepo.class);
        ReflectionTestUtils.setField(areasService, "areaRepo", areaRepo);
    }

    @Test
    void rejectsForbiddenNamesWithoutSaving() {
        for (String name : new String[] { "aaa", "bbb" }) {
            AreaModel area = new AreaModel();
            area.setNombre(name);

            ResponseStatusException exception = assertThrows(
                    ResponseStatusException.class, () -> areasService.saveArea(area));

            assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
            verify(areaRepo, never()).save(area);
        }
    }

    @Test
    void savesAllowedName() {
        AreaModel area = new AreaModel();
        area.setNombre("Administracion");
        when(areaRepo.save(area)).thenReturn(area);

        AreaModel savedArea = areasService.saveArea(area);

        assertSame(area, savedArea);
        verify(areaRepo).save(area);
    }
}
