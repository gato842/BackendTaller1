package com.proyecto.Backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.repository.PersonaRepo;
import com.proyecto.Backend.repository.DatosRepo;
import com.proyecto.Backend.models.DatosModel;
import com.proyecto.Backend.models.PersonaModel;
import com.proyecto.Backend.models.Dto.PersonaConDatosRequestDTO;
import com.proyecto.Backend.models.Dto.PersonaRequestDTO;
import com.proyecto.Backend.models.Dto.PersonaUpdateRequestDTO;

@Service
public class PersonaService {

    private static final String FOTO_POR_DEFECTO = "default.png";

    @Autowired
    private PersonaRepo personaRepo;

    @Autowired
    private DatosRepo datosRepo;

    public PersonaModel getPersona(Integer id) {
        return personaRepo.findById(id).orElse(null);
    }

    public PersonaModel savePersona(PersonaModel persona) {
        return personaRepo.save(persona);
    }

    public List<PersonaModel> getPersonas() {
        return personaRepo.findAll();
    }

    @Transactional
    public PersonaModel savePersonaConDatos(PersonaConDatosRequestDTO request) {
        PersonaModel persona = toModel(request.persona());
        if (personaRepo.existsById(persona.getCodper())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe una persona con ese codper"
            );
        }
        if (datosRepo.existsById(request.ci())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe una cédula con ese número"
            );
        }

        PersonaModel savedPersona = personaRepo.saveAndFlush(persona);
        DatosModel datos = new DatosModel();
        datos.setCi(request.ci());
        datos.setPersona(savedPersona);
        datosRepo.saveAndFlush(datos);

        return savedPersona;
    }

    private PersonaModel toModel(PersonaRequestDTO request) {
        PersonaModel persona = new PersonaModel();
        persona.setCodper(request.codper());
        persona.setNombre(request.nombre());
        persona.setAp(request.ap());
        persona.setAm(request.am());
        persona.setGenero(request.genero().toUpperCase());
        persona.setEstado(1);
        persona.setTipoper(request.tipoper().toUpperCase());
        persona.setFoto(FOTO_POR_DEFECTO);
        return persona;
    }

    @Transactional
    public PersonaModel updatePersona(Integer codper, PersonaUpdateRequestDTO request) {
        PersonaModel persona = findPersona(codper);
        persona.setNombre(request.nombre());
        persona.setAp(request.ap());
        persona.setAm(request.am());
        persona.setGenero(request.genero().toUpperCase());
        persona.setTipoper(request.tipoper().toUpperCase());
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
                HttpStatus.NOT_FOUND, "No existe una persona con codper " + codper
            ));
    }

}
