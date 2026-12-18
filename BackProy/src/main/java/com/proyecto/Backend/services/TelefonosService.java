package com.proyecto.Backend.services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.repository.PersonaRepo;
import com.proyecto.Backend.repository.TelefonosRepo;
import com.proyecto.Backend.models.PersonaModel;
import com.proyecto.Backend.models.TelefonosModel;
import com.proyecto.Backend.models.Dto.TelefonosRequestDTO;
import com.proyecto.Backend.models.Dto.TelefonosLoteRequestDTO;
import com.proyecto.Backend.models.Dto.TelefonoUpdateRequestDTO;


@Service
public class TelefonosService {
    
    @Autowired
    private TelefonosRepo telefonosRepo;

    @Autowired
    private PersonaRepo personaRepo;

    public TelefonosModel getTelefono(Integer id) {
        return telefonosRepo.findById(id).orElse(null);
    }

    public List<TelefonosModel> getTelefonosByPersona(Integer codper) {
        if (!personaRepo.existsById(codper)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No existe una persona con codper " + codper
            );
        }
        return telefonosRepo.findAllByPersona_Codper(codper);
    }

    @Transactional
    public TelefonosModel saveTelefono(TelefonosRequestDTO request) {
        if (telefonosRepo.existsById(request.numero())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe un teléfono con ese número"
            );
        }

        PersonaModel persona = personaRepo.findById(request.codper())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No existe una persona con codper " + request.codper()
            ));

        TelefonosModel telefono = new TelefonosModel();
        telefono.setNumero(request.numero());
        telefono.setPersona(persona);
        return telefonosRepo.saveAndFlush(telefono);
    }

    /**
     * Registra teléfonos después de crear a la persona. La transacción evita altas
     * parciales si algún número ya está registrado o la lista trae duplicados.
     */
    @Transactional
    public List<TelefonosModel> saveTelefonos(TelefonosLoteRequestDTO request) {
        Set<Integer> numerosSinDuplicados = new HashSet<>(request.numeros());
        if (numerosSinDuplicados.size() != request.numeros().size()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La lista de teléfonos no puede contener números repetidos"
            );
        }

        for (Integer numero : request.numeros()) {
            if (telefonosRepo.existsById(numero)) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un teléfono con el número " + numero
                );
            }
        }

        PersonaModel persona = personaRepo.findById(request.codper())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No existe una persona con codper " + request.codper()
            ));

        List<TelefonosModel> telefonos = request.numeros().stream().map(numero -> {
            TelefonosModel telefono = new TelefonosModel();
            telefono.setNumero(numero);
            telefono.setPersona(persona);
            return telefono;
        }).toList();
        return telefonosRepo.saveAllAndFlush(telefonos);
    }

    @Transactional
    public TelefonosModel updateTelefono(Integer numeroActual, TelefonoUpdateRequestDTO request) {
        TelefonosModel telefono = telefonosRepo.findById(numeroActual)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "No existe un teléfono con ese número"
            ));
        if (!numeroActual.equals(request.numero()) && telefonosRepo.existsById(request.numero())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Ya existe un teléfono con ese número"
            );
        }
        if (numeroActual.equals(request.numero())) {
            return telefono;
        }
        TelefonosModel actualizado = new TelefonosModel();
        actualizado.setNumero(request.numero());
        actualizado.setPersona(telefono.getPersona());
        telefonosRepo.saveAndFlush(actualizado);
        telefonosRepo.delete(telefono);
        return actualizado;
    }

    @Transactional
    public void deleteTelefono(Integer numero) {
        if (!telefonosRepo.existsById(numero)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "No existe un teléfono con ese número"
            );
        }
        telefonosRepo.deleteById(numero);
    }

}
