package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.Backend.models.PersonaModel;

public interface PersonaRepo extends JpaRepository<PersonaModel,Integer>  {

    
    
}
