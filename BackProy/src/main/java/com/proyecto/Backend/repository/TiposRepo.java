package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.Backend.models.TiposModel;

public interface TiposRepo extends JpaRepository<TiposModel, Integer> {
    
}
