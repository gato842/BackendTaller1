package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.TextoResponseDTO;
import com.proyecto.Backend.models.Dto.TextoTipoRequestDTO;
import com.proyecto.Backend.models.Dto.TextoTipoResponseDTO;
import jakarta.validation.Valid;


@RestController 
@RequestMapping("/textos")
public class TextosController {
    

    @Autowired 
    private TextosService textosService;

    @GetMapping
    public List<TextoResponseDTO> getTextos(@RequestParam(required = false) Integer estado) {
        return textosService.getTextos(estado);
    }

    @PostMapping("")
    public TextoResponseDTO saveTextos(@RequestBody TextosModel textos) {
        return textosService.saveTextos(textos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TextoResponseDTO> getTexto(@PathVariable Integer id) {
        TextoResponseDTO texto = textosService.getTextoResponseById(id);
        return texto == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(texto);
    }

    @GetMapping("/{id}/tipos")
    public List<TextoTipoResponseDTO> getTiposTexto(@PathVariable Integer id) {
        return textosService.getTiposTexto(id);
    }

    @PostMapping("/{id}/tipos")
    public ResponseEntity<TextoTipoResponseDTO> addTipoTexto(
            @PathVariable Integer id,
            @Valid @RequestBody TextoTipoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(textosService.addTipoTexto(id, request.codtipo()));
    }

    @PutMapping("/{id}/tipos")
    public List<TextoTipoResponseDTO> replaceTiposTexto(
            @PathVariable Integer id,
            @RequestBody List<Integer> codigosTipo) {
        return textosService.replaceTiposTexto(id, codigosTipo);
    }

    @GetMapping("/buscar")
    public List<TextoResponseDTO> buscar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) Integer estado) {
        return textosService.searchByTitulo(titulo, estado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TextoResponseDTO> updateTexto(@PathVariable Integer id, @RequestBody TextosModel texto) {
        TextoResponseDTO actualizado = textosService.updateTextos(id, texto);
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
    public ResponseEntity<TextoResponseDTO> updateEstado(
            @PathVariable Integer id,
            @Valid @RequestBody EstadoUpdateRequestDTO request) {
        TextoResponseDTO actualizado = textosService.updateEstado(id, request.getEstado());
        return actualizado == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(actualizado);
    }
    
}
