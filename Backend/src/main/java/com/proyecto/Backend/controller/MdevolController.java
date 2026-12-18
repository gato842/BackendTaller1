package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.MdevolModel;
import com.proyecto.Backend.services.MdevolService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.proyecto.Backend.models.Dto.DevolucionRequestDTO;
import com.proyecto.Backend.models.Dto.DevolucionResponseDTO;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping("/mdevol")
public class MdevolController {
    
    @Autowired 
    private MdevolService mdevolService;

    @GetMapping("/get")
    public List<DevolucionResponseDTO> get(
            Authentication authentication,
            @RequestParam(required = false) Integer estado) {
        return mdevolService.getMdevolRepo(authentication.getName(), estado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DevolucionResponseDTO> getById(@PathVariable Integer id, Authentication authentication) {
        DevolucionResponseDTO devolucion = mdevolService.getMdevolRepoById(id, authentication.getName());
        return devolucion == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(devolucion);
    }

    @PostMapping
    public ResponseEntity<DevolucionResponseDTO> crear(
            @RequestBody DevolucionRequestDTO request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mdevolService.crearDevolucion(request, authentication.getName()));
    }

    @PatchMapping("/{id}/anular")
    public ResponseEntity<DevolucionResponseDTO> anular(@PathVariable Integer id, Authentication authentication) {
        DevolucionResponseDTO anulada = mdevolService.anularDevolucion(id, authentication.getName());
        return anulada == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(anulada);
    }

}
