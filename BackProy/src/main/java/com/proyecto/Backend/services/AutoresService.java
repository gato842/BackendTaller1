package com.proyecto.Backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.models.AutoresModel;
import com.proyecto.Backend.models.Dto.AutorUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import com.proyecto.Backend.repository.AutoresRepo;

@Service 
public class AutoresService {
    
    @Autowired 
    AutoresRepo autoresRepo;

    public List<AutoresModel> getAllAutores() {
        return autoresRepo.findAll();
    }

    public AutoresModel getAutores(Integer id) {
        return autoresRepo.findById(id).orElse(null);
    }

    public AutoresModel saveAutores(AutoresModel autoresModel) {
        return autoresRepo.save(autoresModel);
    }

    public AutoresModel updateAutores(Integer id, AutorUpdateRequestDTO request) {
        AutoresModel autor = findAutor(id);
        autor.setNombre(request.getNombre());
        autor.setAp(request.getAp());
        autor.setAm(request.getAm());
        autor.setGenero(request.getGenero().toUpperCase());
        return autoresRepo.save(autor);
    }

    public AutoresModel updateEstado(Integer id, EstadoUpdateRequestDTO request) {
        AutoresModel autor = findAutor(id);
        autor.setEstado(request.getEstado());
        return autoresRepo.save(autor);
    }

    private AutoresModel findAutor(Integer id) {
        return autoresRepo.findById(id).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "No existe un autor con id " + id
        ));
    }
}
