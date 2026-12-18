package com.proyecto.Backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.models.AreaModel;
import com.proyecto.Backend.models.Dto.NombreUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import com.proyecto.Backend.repository.AreaRepo;

@Service
public class AreasService {
    
    @Autowired
    private AreaRepo areaRepo;

    public List<AreaModel> getAreas(){
        return areaRepo.findAll();
    }
    
    public AreaModel getArea(Integer id){
        return areaRepo.findById(id).orElse(null);
    }

    public AreaModel saveArea(AreaModel area){
        if("aaa".equals(area.getNombre()) || "bbb".equals(area.getNombre())){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No es permitido este string");
        }else
        return areaRepo.save(area);
    }

    public AreaModel updateArea(Integer id, NombreUpdateRequestDTO request){
        AreaModel area = findArea(id);
        area.setNombre(request.getNombre());
        return areaRepo.save(area);
    }

    public AreaModel updateEstado(Integer id, EstadoUpdateRequestDTO request) {
        AreaModel area = findArea(id);
        area.setEstado(request.getEstado());
        return areaRepo.save(area);
    }

    private AreaModel findArea(Integer id) {
        return areaRepo.findById(id).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "No existe un área con id " + id
        ));
    }
}
