package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.AreaModel;
import com.proyecto.Backend.repository.AreaRepo;


@RestController
@RequestMapping("/api")
public class AreaController {
    
    private AreaRepo areaRepo;
 
    @GetMapping("/area")
    public List<AreaModel> getMethodName() {
        return areaRepo.findAll();
    }
    

}
