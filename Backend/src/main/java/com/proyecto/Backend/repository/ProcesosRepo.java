package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.Backend.models.ProcesosModel;

public interface ProcesosRepo extends JpaRepository<ProcesosModel, Integer> {
    
}
