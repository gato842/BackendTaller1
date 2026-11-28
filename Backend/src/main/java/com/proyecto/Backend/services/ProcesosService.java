package com.proyecto.Backend.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.proyecto.Backend.models.ProcesosModel;
import com.proyecto.Backend.repository.ProcesosRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class ProcesosService {
    
    private final ProcesosRepo procesosrepo;

    public List<ProcesosModel> get() {
        return procesosrepo.findAll();
    }
    
    public ProcesosModel get(Integer id) {
        return procesosrepo.findById(id).orElse(null);
    }
}
