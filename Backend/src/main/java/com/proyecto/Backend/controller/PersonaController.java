package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.proyecto.Backend.models.PersonaModel;
import com.proyecto.Backend.models.Dto.DatosResponseDTO;
import com.proyecto.Backend.models.Dto.PersonaConDatosRequestDTO;
import com.proyecto.Backend.models.Dto.PersonaConDatosResponseDTO;
import com.proyecto.Backend.models.Dto.PersonaDetalleResponseDTO;
import com.proyecto.Backend.models.Dto.PersonaResponseDTO;
import com.proyecto.Backend.models.Dto.TelefonosResponseDTO;
import com.proyecto.Backend.repository.TelefonosRepo;
import com.proyecto.Backend.services.MediaService;
import com.proyecto.Backend.services.PersonaService;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/persona")
public class PersonaController {

    @Autowired
    private PersonaService personaService;

    @Autowired
    private TelefonosRepo telefonosRepo;

    @Autowired
    private MediaService mediaService;

    @GetMapping("/{id}")
    public PersonaDetalleResponseDTO getPersona(@PathVariable Integer id) {
        return buildDetalle(id);
    }

    @GetMapping
    public List<PersonaResponseDTO> getPersonas() {
        return personaService.getPersonas().stream().map(this::toResponse).toList();
    }

    /**
     * Contrato recomendado para consultas del frontend. Incluye CI y teléfonos
     * sin serializar relaciones JPA ni información de usuario.
     */
    @GetMapping("/{id}/detalle")
    public PersonaDetalleResponseDTO getPersonaDetalle(@PathVariable Integer id) {
        return buildDetalle(id);
    }

    private PersonaDetalleResponseDTO buildDetalle(Integer id) {
        PersonaModel persona = personaService.getPersona(id);
        if (persona == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.NOT_FOUND, "No existe una persona con codper " + id
            );
        }
        DatosResponseDTO datos = persona.getDatos() == null ? null :
            new DatosResponseDTO(persona.getDatos().getCi(), persona.getCodper());
        List<TelefonosResponseDTO> telefonos = telefonosRepo.findAllByPersona_Codper(id)
            .stream()
            .map(telefono -> new TelefonosResponseDTO(telefono.getNumero(), id))
            .toList();
        return new PersonaDetalleResponseDTO(toResponse(persona), datos, telefonos);
    }

    @PostMapping(value = "/con-datos", consumes = "application/json")
    public ResponseEntity<PersonaConDatosResponseDTO> savePersonaConDatos(
        @Valid @RequestBody PersonaConDatosRequestDTO request
    ) {
        var result = personaService.savePersonaConDatos(request);
        return buildCreatedResponse(result, request);
    }

    @PostMapping(value = "/con-datos", consumes = "multipart/form-data")
    public ResponseEntity<PersonaConDatosResponseDTO> savePersonaConDatosConFoto(
        @Valid @RequestPart("request") PersonaConDatosRequestDTO request,
        @RequestPart(value = "foto", required = false) MultipartFile foto
    ) {
        String storedPhoto = foto == null || foto.isEmpty() ? null : mediaService.store(foto);
        try {
            var result = storedPhoto == null
                ? personaService.savePersonaConDatos(request)
                : personaService.savePersonaConDatos(request, storedPhoto);
            return buildCreatedResponse(result, request);
        } catch (RuntimeException exception) {
            if (storedPhoto != null) {
                deleteStoredPhotoOnFailure(storedPhoto, exception);
            }
            throw exception;
        }
    }

    private ResponseEntity<PersonaConDatosResponseDTO> buildCreatedResponse(
        PersonaService.PersonaConDatosResult result,
        PersonaConDatosRequestDTO request
    ) {
        PersonaModel saved = result.persona();

        List<TelefonosResponseDTO> telefonosResponse = result.telefonos().stream()
            .map(tel -> new TelefonosResponseDTO(tel.getNumero(), saved.getCodper()))
            .toList();

        PersonaConDatosResponseDTO response = new PersonaConDatosResponseDTO(
            toResponse(saved),
            new DatosResponseDTO(request.ci(), saved.getCodper()),
            telefonosResponse
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(value = "/{id}", consumes = "application/json")
    public PersonaResponseDTO updatePersona(
        @PathVariable Integer id,
        @Valid @RequestBody PersonaConDatosRequestDTO request
    ) {
        return toResponse(personaService.updatePersona(id, request));
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public PersonaResponseDTO updatePersonaConFoto(
        @PathVariable Integer id,
        @Valid @RequestPart("request") PersonaConDatosRequestDTO request,
        @RequestPart(value = "foto", required = false) MultipartFile foto
    ) {
        String storedPhoto = foto == null || foto.isEmpty() ? null : mediaService.store(foto);
        try {
            PersonaModel updated = personaService.updatePersona(id, request, storedPhoto);
            return toResponse(updated);
        } catch (RuntimeException exception) {
            if (storedPhoto != null) {
                deleteStoredPhotoOnFailure(storedPhoto, exception);
            }
            throw exception;
        }
    }

    /** Anulación lógica: conserva el historial y evita borrar la persona físicamente. */
    @PatchMapping("/{id}/anular")
    public PersonaResponseDTO anularPersona(@PathVariable Integer id) {
        return toResponse(personaService.changeEstado(id, 0));
    }

    @PatchMapping("/{id}/habilitar")
    public PersonaResponseDTO habilitarPersona(@PathVariable Integer id) {
        return toResponse(personaService.changeEstado(id, 1));
    }

    private PersonaResponseDTO toResponse(PersonaModel persona) {
        return new PersonaResponseDTO(
            persona.getCodper(), persona.getNombre(), persona.getAp(), persona.getAm(),
            persona.getGenero(), persona.getEstado(), persona.getTipoper(), persona.getFoto(),
            persona.getUsuario() == null ? null : persona.getUsuario().getUsername()
        );
    }

    private void deleteStoredPhotoOnFailure(String fileName, RuntimeException originalException) {
        try {
            mediaService.delete(fileName);
        } catch (RuntimeException cleanupException) {
            originalException.addSuppressed(cleanupException);
        }
    }

}
