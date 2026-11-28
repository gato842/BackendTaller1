package com.proyecto.Backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.models.TiposModel;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.NombreUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.TipoDigitalUpdateRequestDTO;
import com.proyecto.Backend.repository.TiposRepo;

@Service 
public class TiposService {
    
    @Autowired 
    private TiposRepo tipoRepo;

    public List<TiposModel> getTipos(){
        return tipoRepo.findAll();
    }

    public TiposModel getTipo(Integer id){
        return tipoRepo.findById(id).orElse(null);
    }
    public TiposModel saveTipo(TiposModel tipo){
        return tipoRepo.save(tipo);
    }

    public TiposModel updateTipo(Integer id, NombreUpdateRequestDTO request){
        TiposModel tipo = findTipo(id);
        tipo.setNombre(request.getNombre());
        return tipoRepo.save(tipo);
    }

    public TiposModel updateSw(Integer id, TipoDigitalUpdateRequestDTO request) {
        TiposModel tipo = findTipo(id);
        tipo.setSw(request.getSw());
        return tipoRepo.save(tipo);
    }

    public TiposModel updateEstado(Integer id, EstadoUpdateRequestDTO request) {
        TiposModel tipo = findTipo(id);
        tipo.setEstado(request.getEstado());
        return tipoRepo.save(tipo);
    }

    private TiposModel findTipo(Integer id) {
        return tipoRepo.findById(id).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "No existe un tipo con id " + id
        ));
    }

    public boolean deleteTipo(Integer id){
        TiposModel tipo = getTipo(id);
        if(tipo != null){
            tipoRepo.delete(tipo);
            return true;
        }
        return false;
    }
}
