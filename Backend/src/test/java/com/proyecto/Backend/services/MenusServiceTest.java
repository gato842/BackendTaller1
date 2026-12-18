package com.proyecto.Backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.invocation.InvocationOnMock;

import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.Dto.MenuRequestDTO;
import com.proyecto.Backend.repository.MenuRepo;
import com.proyecto.Backend.repository.ProcesosRepo;

class MenusServiceTest {

    @Test
    void createsMenuWithoutClientSuppliedCodeAndReturnsGeneratedCode() {
        MenuRepo menuRepo = mock(MenuRepo.class);
        MenusService service = new MenusService(menuRepo, mock(ProcesosRepo.class));
        when(menuRepo.save(any(MenuModel.class))).thenAnswer(this::assignGeneratedCode);

        var response = service.create(new MenuRequestDTO("  Catálogo  "));

        assertEquals(17, response.codm());
        assertEquals("Catálogo", response.nombre());
        assertEquals(1, response.estado());
        verify(menuRepo).save(any(MenuModel.class));
    }

    private MenuModel assignGeneratedCode(InvocationOnMock invocation) {
        MenuModel menu = invocation.getArgument(0);
        assertNull(menu.getCodm());
        menu.setCodm(17);
        return menu;
    }
}
