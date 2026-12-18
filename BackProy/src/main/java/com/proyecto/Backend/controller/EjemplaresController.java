package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.EjemplaresModel;
import com.proyecto.Backend.services.EjemplaresService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.http.ResponseEntity;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import jakarta.validation.Valid;



@RestController 
@RequestMapping ("/ejemplares")
public class EjemplaresController {

    @Autowired 
    private EjemplaresService ejemplaresService;

    @GetMapping("/get")
    public List<EjemplaresModel> getEjemplaresRepo(@RequestParam(required = false) Integer estado) {
        return ejemplaresService.getEjemplaresRepo(estado);
    }
    @PostMapping("/post")
    public EjemplaresModel saveEjemplaresRepo(@RequestBody EjemplaresModel ejemplares) {
        return ejemplaresService.saveEjemplaresRepo(ejemplares);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EjemplaresModel> getEjemplar(@PathVariable Integer id) {
        EjemplaresModel ejemplar = ejemplaresService.getEjemplaresRepoById(id);
        return ejemplar == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(ejemplar);
    }

    @GetMapping("/texto/{codt}")
    public List<EjemplaresModel> getByTexto(
            @PathVariable Integer codt,
            @RequestParam(required = false) Integer estado) {
        return ejemplaresService.getByTexto(codt, estado);
    }

    @GetMapping("/disponibles")
    public List<EjemplaresModel> getDisponibles() {
        return ejemplaresService.getByDisponible(1);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EjemplaresModel> updateEjemplar(@PathVariable Integer id, @RequestBody EjemplaresModel cambios) {
        EjemplaresModel actualizado = ejemplaresService.updateEjemplaresRepo(id, cambios);
        return actualizado == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deshabilitarEjemplar(@PathVariable Integer id) {
        if (ejemplaresService.getEjemplaresRepoById(id) == null) {
            return ResponseEntity.notFound().build();
        }
        ejemplaresService.deleteEjemplaresRepo(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<EjemplaresModel> updateEstado(
            @PathVariable Integer id,
            @Valid @RequestBody EstadoUpdateRequestDTO request) {
        EjemplaresModel actualizado = ejemplaresService.updateEstado(id, request.getEstado());
        return actualizado == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(actualizado);
    }
    
    
}
