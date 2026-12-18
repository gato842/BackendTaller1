package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.Backend.models.AutoresModel;

public interface AutoresRepo extends JpaRepository<AutoresModel, Integer> {
    
}
