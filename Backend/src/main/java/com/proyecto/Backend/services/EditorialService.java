package com.proyecto.Backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.models.EditorialModel;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.NombreUpdateRequestDTO;
import com.proyecto.Backend.repository.EditorialRepo;

@Service 
public class EditorialService {
    
    @Autowired 
    private EditorialRepo editorialRepo;

    public List<EditorialModel> getEditoriales() {
        return editorialRepo.findAll();
    }

    public EditorialModel getEditorial(Integer id) {
        return editorialRepo.findById(id).orElse(null);
    }

    public EditorialModel setEditorial(EditorialModel editorial) {
        return editorialRepo.save(editorial);
    }

    public EditorialModel updateEditorial(Integer id, NombreUpdateRequestDTO request) {
        EditorialModel editorial = editorialRepo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una editorial con id " + id)
        );
        editorial.setNombre(request.getNombre());
        return editorialRepo.save(editorial);
    }

    public EditorialModel updateEstado(Integer id, EstadoUpdateRequestDTO request) {
        EditorialModel editorial = editorialRepo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una editorial con id " + id)
        );
        editorial.setEstado(request.getEstado());
        return editorialRepo.save(editorial);
    }
}
