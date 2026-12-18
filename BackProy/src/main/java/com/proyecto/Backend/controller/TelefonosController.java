package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;


import com.proyecto.Backend.models.Dto.TelefonosRequestDTO;
import com.proyecto.Backend.models.Dto.TelefonosResponseDTO;
import com.proyecto.Backend.models.Dto.TelefonosLoteRequestDTO;
import com.proyecto.Backend.models.Dto.TelefonoUpdateRequestDTO;
import com.proyecto.Backend.services.TelefonosService;


@RestController
@RequestMapping("/telefonos")
public class TelefonosController {
    
    @Autowired
    private TelefonosService telefonosService;

    @GetMapping("/{id}")
    public TelefonosResponseDTO getTelefono(@PathVariable Integer id) {
        var telefono = telefonosService.getTelefono(id);
        if (telefono == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No existe un teléfono con ese número"
            );
        }
        return new TelefonosResponseDTO(
            telefono.getNumero(),
            telefono.getPersona().getCodper()
        );
    }

    @GetMapping("/persona/{codper}")
    public List<TelefonosResponseDTO> getTelefonosByPersona(@PathVariable Integer codper) {
        return telefonosService.getTelefonosByPersona(codper).stream()
            .map(telefono -> new TelefonosResponseDTO(
                telefono.getNumero(),
                telefono.getPersona().getCodper()
            ))
            .toList();
    }

    @PostMapping("/")
    public ResponseEntity<TelefonosResponseDTO> saveTelefono(
        @Valid @RequestBody TelefonosRequestDTO telefono
    ) {
        var saved = telefonosService.saveTelefono(telefono);
        return ResponseEntity.status(HttpStatus.CREATED).body(
            new TelefonosResponseDTO(saved.getNumero(), saved.getPersona().getCodper())
        );
    }

    @PostMapping("/lote")
    public ResponseEntity<List<TelefonosResponseDTO>> saveTelefonos(
        @Valid @RequestBody TelefonosLoteRequestDTO request
    ) {
        List<TelefonosResponseDTO> response = telefonosService.saveTelefonos(request)
            .stream()
            .map(telefono -> new TelefonosResponseDTO(
                telefono.getNumero(), telefono.getPersona().getCodper()
            ))
            .toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{numeroActual}")
    public TelefonosResponseDTO updateTelefono(
        @PathVariable Integer numeroActual,
        @Valid @RequestBody TelefonoUpdateRequestDTO request
    ) {
        var saved = telefonosService.updateTelefono(numeroActual, request);
        return new TelefonosResponseDTO(saved.getNumero(), saved.getPersona().getCodper());
    }

    @DeleteMapping("/{numero}")
    public ResponseEntity<Void> deleteTelefono(@PathVariable Integer numero) {
        telefonosService.deleteTelefono(numero);
        return ResponseEntity.noContent().build();
    }

}
