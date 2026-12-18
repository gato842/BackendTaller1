package com.proyecto.Backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.RolesModel;
import com.proyecto.Backend.models.Usuario;
import com.proyecto.Backend.repository.MenuRepo;
import com.proyecto.Backend.repository.RolesRepo;
import com.proyecto.Backend.repository.UsuariosRepo;

class RolesServiceTest {

    private RolesService service;
    private RolesRepo rolesRepo;
    private MenuRepo menuRepo;
    private UsuariosRepo usersRepo;

    @BeforeEach
    void setUp() {
        rolesRepo = mock(RolesRepo.class);
        menuRepo = mock(MenuRepo.class);
        usersRepo = mock(UsuariosRepo.class);
        service = new RolesService(rolesRepo, menuRepo, usersRepo);
    }

    @Test
    void replacesMenuAssignmentsForTheSelectedRole() {
        RolesModel role = activeRole(2);
        MenuModel assignedMenu = menu(10);
        MenuModel otherMenu = menu(11);
        when(rolesRepo.findById(2)).thenReturn(Optional.of(role));
        when(menuRepo.findAll()).thenReturn(List.of(assignedMenu, otherMenu));
        when(menuRepo.findAllById(List.of(10))).thenReturn(List.of(assignedMenu));
        when(rolesRepo.getMenus(2)).thenReturn(List.of(assignedMenu));

        service.assignMenus(2, List.of(10));

        assertTrue(assignedMenu.getRoles().contains(role));
        assertTrue(otherMenu.getRoles().isEmpty());
        verify(menuRepo).saveAll(List.of(assignedMenu, otherMenu));
    }

    @Test
    void replacesUserRolesWithOnlyRequestedActiveRoles() {
        Usuario user = new Usuario();
        user.setUsername("operador");
        RolesModel role = activeRole(5);
        when(usersRepo.findById("operador")).thenReturn(Optional.of(user));
        when(rolesRepo.findAllById(List.of(5))).thenReturn(List.of(role));

        var result = service.assignRolesToUser("operador", List.of(5));

        assertEquals(List.of(role), user.getRoles());
        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getCodr());
        verify(usersRepo).save(user);
    }

    private RolesModel activeRole(Integer id) {
        RolesModel role = new RolesModel();
        role.setCodr(id);
        role.setNombre("ROLE_USER");
        role.setEstado(1);
        return role;
    }

    private MenuModel menu(Integer id) {
        MenuModel menu = new MenuModel();
        menu.setCodm(id);
        menu.setEstado(1);
        menu.setProcesos(List.of());
        menu.setRoles(new ArrayList<>());
        return menu;
    }
}
