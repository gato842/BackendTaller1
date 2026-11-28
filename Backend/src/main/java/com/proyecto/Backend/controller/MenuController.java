package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

import com.proyecto.Backend.models.Dto.MenuResponseDTO;
import com.proyecto.Backend.models.Dto.ProcesoResponseDTO;
import com.proyecto.Backend.models.Dto.MenuRequestDTO;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import com.proyecto.Backend.services.MenusService;




@RestController
@RequestMapping("/menu")
public class MenuController {
    
    @Autowired
    private MenusService menusService;

    @GetMapping({"", "/"})
    public List<MenuResponseDTO> getMenus(@RequestParam(required = false) Integer estado) {
        return menusService.get(estado);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<MenuResponseDTO> getMenu(@PathVariable Integer id) {
        MenuResponseDTO menu = menusService.getById(id);
        return menu == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(menu);
    }

    @GetMapping("/{id}/procesos")
    public List<ProcesoResponseDTO> getProcesos(@PathVariable Integer id) {
        return menusService.getProcesos(id);
    }

    @PostMapping({"", "/"})
    public ResponseEntity<MenuResponseDTO> create(@Valid @RequestBody MenuRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menusService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MenuResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody MenuRequestDTO request) {
        MenuResponseDTO menu = menusService.update(id, request);
        return menu == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(menu);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<MenuResponseDTO> updateEstado(
            @PathVariable Integer id,
            @Valid @RequestBody EstadoUpdateRequestDTO request) {
        MenuResponseDTO menu = menusService.updateEstado(id, request.getEstado());
        return menu == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(menu);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        return menusService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/procesos")
    public ResponseEntity<MenuResponseDTO> assignProcesses(
            @PathVariable Integer id,
            @RequestBody List<Integer> processIds) {
        return ResponseEntity.ok(menusService.assignProcesses(id, processIds));
    }
}
