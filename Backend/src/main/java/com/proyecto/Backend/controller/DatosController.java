package com.proyecto.Backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.models.Dto.DatosRequestDTO;
import com.proyecto.Backend.models.Dto.DatosResponseDTO;
import com.proyecto.Backend.services.DatosService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/datos")
public class DatosController {

    @Autowired
    private DatosService datosService;

    @GetMapping("/{ci}")
    public DatosResponseDTO getDatos(@PathVariable Integer ci) {
        var datos = datosService.getDatos(ci);
        if (datos == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No existe una cédula con ese número"
            );
        }
        return new DatosResponseDTO(datos.getCi(), datos.getPersona().getCodper());
    }

    @PostMapping("/")
    public ResponseEntity<DatosResponseDTO> saveDatos(
        @Valid @RequestBody DatosRequestDTO request
    ) {
        var saved = datosService.saveDatos(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
            new DatosResponseDTO(saved.getCi(), saved.getPersona().getCodper())
        );
    }
}
