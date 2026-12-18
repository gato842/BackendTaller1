package com.proyecto.Backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.models.Usuario;
import com.proyecto.Backend.models.Dto.MediaUploadResponseDTO;
import com.proyecto.Backend.repository.UsuariosRepo;
import com.proyecto.Backend.services.MediaService;
import com.proyecto.Backend.services.PersonaService;

@RestController
@RequestMapping("/media")
public class MediaController {

    @Autowired
    private MediaService mediaService;

    @Autowired
    private PersonaService personaService;

    @Autowired
    private UsuariosRepo usuariosRepo;

    @PostMapping
    public ResponseEntity<MediaUploadResponseDTO> upload(
            @RequestParam("foto") MultipartFile foto,
            Authentication authentication
    ) {
        Usuario usuario = getAuthenticatedUser(authentication);
        String fileName = mediaService.store(foto);
        Integer codper = usuario.getPersona() == null ? null : usuario.getPersona().getCodper();

        if (codper != null) {
            savePersonaPhoto(codper, fileName);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MediaUploadResponseDTO(fileName, "/media/" + fileName, codper));
    }

    @PutMapping("/persona/{codper}/foto")
    public MediaUploadResponseDTO updatePersonaPhoto(
            @PathVariable Integer codper,
            @RequestParam("foto") MultipartFile foto,
            Authentication authentication
    ) {
        getAuthenticatedUser(authentication);
        String fileName = mediaService.store(foto);
        savePersonaPhoto(codper, fileName);
        return new MediaUploadResponseDTO(fileName, "/media/" + fileName, codper);
    }

    @GetMapping("/persona/{codper}/foto")
    public ResponseEntity<Resource> getPersonaPhoto(@PathVariable Integer codper) {
        var persona = personaService.getPersona(codper);
        if (persona == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No existe una persona con codper " + codper + ".");
        }
        if (persona.getFoto() == null || persona.getFoto().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "La persona no tiene una foto registrada.");
        }
        return imageResponse(persona.getFoto());
    }

    @GetMapping("/{fileName:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        return imageResponse(fileName);
    }

    private ResponseEntity<Resource> imageResponse(String fileName) {
        Resource resource = mediaService.loadAsResource(fileName);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(fileName).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(mediaService.getMediaType(fileName))
                .body(resource);
    }

    private Usuario getAuthenticatedUser(Authentication authentication) {
        if (authentication == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debe iniciar sesión.");
        }
        return usuariosRepo.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario autenticado no encontrado."));
    }

    private void savePersonaPhoto(Integer codper, String fileName) {
        try {
            personaService.updateFoto(codper, fileName);
        } catch (RuntimeException exception) {
            try {
                mediaService.delete(fileName);
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }
}
