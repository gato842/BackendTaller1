package com.proyecto.Backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.repository.PersonaRepo;
import com.proyecto.Backend.repository.DatosRepo;
import com.proyecto.Backend.models.DatosModel;
import com.proyecto.Backend.models.PersonaModel;
import com.proyecto.Backend.models.Dto.DatosRequestDTO;


@Service
public class DatosService {
    
    @Autowired
    private DatosRepo datosRepo;

    @Autowired
    private PersonaRepo personaRepo;

    public DatosModel getDatos(Integer id) {
        return datosRepo.findById(id).orElse(null);
    }

    @Transactional
    public DatosModel saveDatos(DatosRequestDTO request) {
        if (datosRepo.existsById(request.ci())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe una cédula con ese número"
            );
        }

        if (datosRepo.existsByPersona_Codper(request.codper())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La persona ya tiene una cédula registrada"
            );
        }

        PersonaModel persona = personaRepo.findById(request.codper())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No existe una persona con codper " + request.codper()
            ));

        DatosModel datos = new DatosModel();
        datos.setCi(request.ci());
        datos.setPersona(persona);
        return datosRepo.saveAndFlush(datos);
    }
}
