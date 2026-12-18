package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.AreaModel;
import com.proyecto.Backend.models.Dto.EstadoUpdateRequestDTO;
import com.proyecto.Backend.models.Dto.NombreUpdateRequestDTO;
import com.proyecto.Backend.services.AreasService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api")
public class AreaController {
    
    @Autowired
    private AreasService areaService;
 
    @GetMapping("/areas")
    public List<AreaModel> getMethodName() {
        return areaService.getAreas();
    }
    @GetMapping("/areas/{id}")
    public AreaModel getArea(@PathVariable Integer id) {
        return areaService.getArea(id);
    }

    @PostMapping("/area/")
    public AreaModel postMethodName(@RequestBody AreaModel area) {
        return areaService.saveArea(area);
    }

    @PutMapping("/area/{id}")
    public AreaModel putMethodName(
        @PathVariable Integer id,
        @Valid @RequestBody NombreUpdateRequestDTO request
    ) {
        return areaService.updateArea(id, request);
    }

    @PatchMapping("/area/{id}/estado")
    public AreaModel updateEstado(
        @PathVariable Integer id,
        @Valid @RequestBody EstadoUpdateRequestDTO request
    ) {
        return areaService.updateEstado(id, request);
    }

}
