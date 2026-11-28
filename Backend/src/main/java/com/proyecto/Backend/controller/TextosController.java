package com.proyecto.Backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.TextosModel;
import com.proyecto.Backend.services.TextosService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import jakarta.validation.Valid;


@RestController 
@RequestMapping("/textos")
public class TextosController {
    

    @Autowired 
    private TextosService textosService;

    @GetMapping
    public Iterable<TextosModel> getTextos(@RequestParam(required = false) Integer estado) {
        return textosService.getTextos(estado);
    }

    @PostMapping("")
    public TextosModel saveTextos(@RequestBody TextosModel textos) {
        return textosService.saveTextos(textos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TextosModel> getTexto(@PathVariable Integer id) {
        TextosModel texto = textosService.getTextosById(id);
        return texto == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(texto);
    }

    @GetMapping("/buscar")
    public Iterable<TextosModel> buscar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) Integer estado) {
        return textosService.searchByTitulo(titulo, estado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TextosModel> updateTexto(@PathVariable Integer id, @RequestBody TextosModel texto) {
        TextosModel actualizado = textosService.updateTextos(id, texto);
        return actualizado == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTextos(@PathVariable Integer id) {
        if (textosService.getTextosById(id) == null) {
            return ResponseEntity.notFound().build();
        }
        textosService.deleteTextos(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<TextosModel> updateEstado(
            @PathVariable Integer id,
            @Valid @RequestBody EstadoUpdateRequestDTO request) {
        TextosModel actualizado = textosService.updateEstado(id, request.getEstado());
        return actualizado == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(actualizado);
    }
    
}
