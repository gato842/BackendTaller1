package com.proyecto.Backend.services;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.repository.PersonaRepo;
import com.proyecto.Backend.repository.DatosRepo;
import com.proyecto.Backend.repository.TelefonosRepo;
import com.proyecto.Backend.models.DatosModel;
import com.proyecto.Backend.models.PersonaModel;
import com.proyecto.Backend.models.TelefonosModel;
import com.proyecto.Backend.models.Dto.PersonaConDatosRequestDTO;
import com.proyecto.Backend.models.Dto.PersonaRequestDTO;

@Service
public class PersonaService {

    private static final String FOTO_POR_DEFECTO = "io-images-person-1824147_1920.png";

    @Autowired
    private PersonaRepo personaRepo;

    @Autowired
    private DatosRepo datosRepo;

    @Autowired
    private TelefonosRepo telefonosRepo;

    public PersonaModel getPersona(Integer id) {
        return personaRepo.findById(id).orElse(null);
    }

    public PersonaModel savePersona(PersonaModel persona) {
        return personaRepo.save(persona);
    }

    @Transactional
    public PersonaModel updateFoto(Integer codper, String foto) {
        PersonaModel persona = findPersona(codper);
        persona.setFoto(foto);
        return personaRepo.saveAndFlush(persona);
    }

    public List<PersonaModel> getPersonas() {
        return personaRepo.findAll();
    }

    @Transactional
    public PersonaConDatosResult savePersonaConDatos(PersonaConDatosRequestDTO request) {
        return savePersonaConDatos(request, null);
    }

    @Transactional
    public PersonaConDatosResult savePersonaConDatos(PersonaConDatosRequestDTO request, String foto) {
        if (datosRepo.existsById(request.ci())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cédula con ese número");
        }

        // 1. Guardar persona
        PersonaModel persona = toModel(request.persona());
        if (foto != null) {
            persona.setFoto(foto);
        }
        PersonaModel savedPersona = personaRepo.saveAndFlush(persona);

        // 2. Guardar CI
        DatosModel datos = new DatosModel();
        datos.setCi(request.ci());
        datos.setPersona(savedPersona);
        datosRepo.saveAndFlush(datos);

        // 3. Guardar teléfonos (si existen)
        List<TelefonosModel> savedTelefonos;
        if (request.telefonos() != null && !request.telefonos().isEmpty()) {
            List<TelefonosModel> telefonos = request.telefonos().stream().map(numero -> {
                TelefonosModel tel = new TelefonosModel();
                tel.setNumero(numero);
                tel.setPersona(savedPersona);
                return tel;
            }).toList();
            savedTelefonos = telefonosRepo.saveAllAndFlush(telefonos);
        } else {
            savedTelefonos = Collections.emptyList();
        }

        return new PersonaConDatosResult(savedPersona, savedTelefonos);
    }

    /** Resultado interno que agrupa persona + teléfonos guardados. */
    public record PersonaConDatosResult(
        PersonaModel persona,
        List<TelefonosModel> telefonos
    ) {}

    private PersonaModel toModel(PersonaRequestDTO request) {
        PersonaModel persona = new PersonaModel();
        persona.setNombre(request.getNombre());
        persona.setAp(request.getAp());
        persona.setAm(request.getAm());
        persona.setGenero(request.getGenero().toUpperCase());
        persona.setEstado(1);
        persona.setTipoper(request.getTipoper().toUpperCase());
        persona.setFoto(FOTO_POR_DEFECTO);
        return persona;
    }

    @Transactional
    public PersonaModel updatePersona(Integer codper, PersonaConDatosRequestDTO request) {
        return updatePersona(codper, request, null);
    }

    @Transactional
    public PersonaModel updatePersona(Integer codper, PersonaConDatosRequestDTO request, String foto) {
        PersonaModel persona = findPersona(codper);
        PersonaRequestDTO personaRequest = request.persona();
        persona.setNombre(personaRequest.getNombre());
        persona.setAp(personaRequest.getAp());
        persona.setAm(personaRequest.getAm());
        persona.setGenero(personaRequest.getGenero().toUpperCase());
        persona.setTipoper(personaRequest.getTipoper().toUpperCase());
        if (foto != null) {
            persona.setFoto(foto);
        }

        Optional<DatosModel> datosActuales = datosRepo.findByPersona_Codper(codper);
        Optional<DatosModel> datosConCiSolicitada = datosRepo.findById(request.ci());
        if (datosConCiSolicitada.isPresent()
                && !datosConCiSolicitada.get().getPersona().getCodper().equals(codper)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cédula con ese número");
        }

        if (datosActuales.isPresent()
                && !datosActuales.get().getCi().equals(request.ci())) {
            datosRepo.delete(datosActuales.get());
            datosRepo.flush();
        }

        if (datosActuales.isEmpty()
                || !datosActuales.get().getCi().equals(request.ci())) {
            DatosModel datos = new DatosModel();
            datos.setCi(request.ci());
            datos.setPersona(persona);
            datosRepo.saveAndFlush(datos);
        }

        telefonosRepo.deleteAll(telefonosRepo.findAllByPersona_Codper(codper));
        telefonosRepo.flush();
        if (request.telefonos() != null && !request.telefonos().isEmpty()) {
            List<TelefonosModel> telefonos = request.telefonos().stream().map(numero -> {
                TelefonosModel telefono = new TelefonosModel();
                telefono.setNumero(numero);
                telefono.setPersona(persona);
                return telefono;
            }).toList();
            telefonosRepo.saveAllAndFlush(telefonos);
        }

        return personaRepo.saveAndFlush(persona);
    }

    @Transactional
    public PersonaModel changeEstado(Integer codper, Integer estado) {
        PersonaModel persona = findPersona(codper);
        persona.setEstado(estado);
        return personaRepo.saveAndFlush(persona);
    }

    private PersonaModel findPersona(Integer codper) {
        return personaRepo.findById(codper)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe una persona con codper " + codper));
    }

}
