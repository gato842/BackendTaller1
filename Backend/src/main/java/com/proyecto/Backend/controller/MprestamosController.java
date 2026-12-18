package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.MprestamoModel;
import com.proyecto.Backend.services.MprestamoService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.proyecto.Backend.models.Dto.PrestamoRequestDTO;
import com.proyecto.Backend.models.Dto.PrestamoResponseDTO;
import org.springframework.security.core.Authentication;


@RestController 
@RequestMapping ("/mprestamos")
public class MprestamosController {
    
    @Autowired 
    private MprestamoService mprestamoService;

    @GetMapping("get")
    public List<PrestamoResponseDTO> get(Authentication authentication) {
        return mprestamoService.getMprestamoRepo(authentication.getName());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrestamoResponseDTO> getById(@PathVariable Integer id, Authentication authentication) {
        PrestamoResponseDTO prestamo = mprestamoService.getMprestamoRepoById(id, authentication.getName());
        return prestamo == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(prestamo);
    }

    @PostMapping
    public ResponseEntity<PrestamoResponseDTO> crear(
            @RequestBody PrestamoRequestDTO request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mprestamoService.crearPrestamo(request, authentication.getName()));
    }

    @PatchMapping("/{id}/anular")
    public ResponseEntity<PrestamoResponseDTO> anular(@PathVariable Integer id, Authentication authentication) {
        PrestamoResponseDTO anulada = mprestamoService.anularPrestamo(id, authentication.getName());
        return anulada == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(anulada);
    }

}
