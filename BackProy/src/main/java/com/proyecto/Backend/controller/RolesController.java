package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

import com.proyecto.Backend.models.Dto.MenuResponseDTO;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.RolDto;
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

    @GetMapping({"", "/"})
    public List<RolesModel> getRoles(@org.springframework.web.bind.annotation.RequestParam(required = false) Integer estado) {
        return rolesService.get(estado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolesModel> get(@PathVariable Integer id) {
        RolesModel role = rolesService.getById(id);
        return role == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(role);
    }

    @GetMapping("/usuario/{username}")
    public List<RolDto> getRolesByUsuario(@PathVariable String username) {
        return usuarioService.getRolesPorUsuario(username);
    }

    @GetMapping("/{id}/menus")
    public List<MenuResponseDTO> getMenus(@PathVariable("id") Integer id) {
        return rolesService.getMenusRol(id);
    }

    @PostMapping({"", "/"})
    public ResponseEntity<RolesModel> create(@Valid @RequestBody RolDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rolesService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RolesModel> update(@PathVariable Integer id, @Valid @RequestBody RolDto request) {
        RolesModel role = rolesService.update(id, request);
        return role == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(role);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<RolesModel> updateEstado(
            @PathVariable Integer id,
            @Valid @RequestBody EstadoUpdateRequestDTO request) {
        RolesModel role = rolesService.updateEstado(id, request.getEstado());
        return role == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(role);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        return rolesService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/menus")
    public ResponseEntity<List<MenuResponseDTO>> assignMenus(
            @PathVariable Integer id,
            @RequestBody List<Integer> menuIds) {
        return ResponseEntity.ok(rolesService.assignMenus(id, menuIds));
    }

    @PutMapping("/usuario/{username}")
    public ResponseEntity<List<RolDto>> assignRolesToUser(
            @PathVariable String username,
            @RequestBody List<Integer> roleIds) {
        return ResponseEntity.ok(rolesService.assignRolesToUser(username, roleIds));
    }
}