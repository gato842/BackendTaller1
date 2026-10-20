package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.Backend.models.EditorialModel;

public interface EditorialRepo extends JpaRepository<EditorialModel, Integer> {
    
}
