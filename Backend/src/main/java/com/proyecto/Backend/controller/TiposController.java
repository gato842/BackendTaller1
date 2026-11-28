package com.proyecto.Backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.TiposModel;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.NombreUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.TipoDigitalUpdateRequestDTO;
import com.proyecto.Backend.services.TiposService;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Valid;




@RestController 
@RequestMapping("/tipos")
public class TiposController {
    
    @Autowired
    private TiposService tiposService;

    @GetMapping("/tipos")
    public List<TiposModel> get() {
        return tiposService.getTipos();
    }
    @GetMapping("/tipo/{id}")
    public TiposModel getTipoById(@PathVariable Integer id) {
        return tiposService.getTipo(id);
    }
    
    @PostMapping("/tipo/")
    public TiposModel postMethodName(@RequestBody TiposModel entity) {
        return tiposService.saveTipo(entity);
    }
    @PutMapping({"tipos/{id}", "tipo/{id}"})
    public TiposModel putMethodName(
        @PathVariable Integer id,
        @Valid @RequestBody NombreUpdateRequestDTO request
    ) {
        return tiposService.updateTipo(id, request);
    }

    @PatchMapping({"tipo/{id}/estado", "tipos/{id}/estado"})
    public TiposModel updateEstado(
        @PathVariable Integer id,
        @Valid @RequestBody EstadoUpdateRequestDTO request
    ) {
        return tiposService.updateEstado(id, request);
    }

    @PatchMapping("tipo/{id}/sw")
    public TiposModel updateSw(
        @PathVariable Integer id,
        @Valid @RequestBody TipoDigitalUpdateRequestDTO request
    ) {
        return tiposService.updateSw(id, request);
    }
    
    
}