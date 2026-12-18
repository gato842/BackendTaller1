package com.proyecto.Backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.EditorialModel;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.NombreUpdateRequestDTO;
import com.proyecto.Backend.services.EditorialService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import jakarta.validation.Valid;

@RestController 
@RequestMapping("/editorial")
public class EditorialController {
    
    @Autowired
    private EditorialService editorialService;

    @GetMapping("/editoriales")
    public List<EditorialModel> get() {
        return editorialService.getEditoriales();
    }

    @GetMapping("/{id}")
    public EditorialModel getEditorial(@PathVariable Integer id) {
        return editorialService.getEditorial(id);
    }

    @PostMapping("/post")
    public EditorialModel postEditorial(@RequestBody EditorialModel entity) {
        return editorialService.setEditorial(entity);
    }
    @PutMapping({"/put/{id}", "/{id}"})
    public EditorialModel putEditorial(
        @PathVariable Integer id,
        @Valid @RequestBody NombreUpdateRequestDTO request
    ) {
        return editorialService.updateEditorial(id, request);
    }

    @PatchMapping({"/{id}/estado", "/put/{id}/estado"})
    public EditorialModel updateEstado(
        @PathVariable Integer id,
        @Valid @RequestBody EstadoUpdateRequestDTO request
    ) {
        return editorialService.updateEstado(id, request);
    }
}
