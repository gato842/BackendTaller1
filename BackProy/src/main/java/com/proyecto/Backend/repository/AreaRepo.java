package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.Backend.models.AreaModel;

 
public interface AreaRepo extends JpaRepository<AreaModel, Integer> {
    
}
