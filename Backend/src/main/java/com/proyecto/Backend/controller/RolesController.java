package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.RolesModel;
import com.proyecto.Backend.services.RolesService;
import com.proyecto.Backend.services.UsuarioService;

@RestController
@RequestMapping("/roles")
public class RolesController {

    @Autowired
    private RolesService rolesService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/")
    public List<RolesModel> getRoles() {
        return rolesService.get();
    }

    @GetMapping("/{id}")
    public RolesModel get(@PathVariable Integer id) {
        return rolesService.getById(id);
    }
    
// Endpoint faltante para resolver /roles/usuario/{username}
    @GetMapping("/usuario/{username}")
    public List getRolesByUsuario(@PathVariable String username) {
        return usuarioService.getRolesPorUsuario(username);
    }

    @GetMapping("/{id}/menus")
    public List<MenuModel> getMenus(@PathVariable("id") Integer id) {
        return rolesService.getMenusRol(id);
    }
}