package com.proyecto.Backend.controller;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.ProcesosModel;
import com.proyecto.Backend.services.ProcesosService;



@RestController
@RequestMapping("/proceso")
public class ProcesosController {
    
    @Autowired
    private ProcesosService procesosService;

    @GetMapping("/")
    public List<ProcesosModel> getMethodName() {
        return procesosService.get();
    }
    @GetMapping("/{id}")
    public ProcesosModel getProceso(@PathVariable Integer id) {
        return procesosService.get(id);
    }
    
    
}