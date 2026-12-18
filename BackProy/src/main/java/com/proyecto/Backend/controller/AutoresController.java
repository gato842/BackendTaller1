package com.proyecto.Backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.AutoresModel;
import com.proyecto.Backend.models.Dto.AutorUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import com.proyecto.Backend.services.AutoresService;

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
@RequestMapping("/autores")
public class AutoresController {
    
    @Autowired
    private AutoresService autoresService;

    @GetMapping("/autores")
    public List<AutoresModel> get() {
        return autoresService.getAllAutores();
    }
    @GetMapping("/{id}")
    public AutoresModel getAutores(@PathVariable Integer id) {
        return autoresService.getAutores(id);
    }
    @PostMapping("/autor")
    public AutoresModel post(@RequestBody AutoresModel entity) {
        
        return autoresService.saveAutores(entity);
    }
    @PutMapping({"autor/{id}", "/{id}"})
    public AutoresModel put(
        @PathVariable Integer id,
        @Valid @RequestBody AutorUpdateRequestDTO request
    ) {
        return autoresService.updateAutores(id, request);
    }

    @PatchMapping({"autor/{id}/estado", "/{id}/estado"})
    public AutoresModel updateEstado(
        @PathVariable Integer id,
        @Valid @RequestBody EstadoUpdateRequestDTO request
    ) {
        return autoresService.updateEstado(id, request);
    }
    
    
    
}
