package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.Backend.models.DatosModel;

public interface DatosRepo extends JpaRepository<DatosModel,Integer> {

    boolean existsByPersona_Codper(Integer codper);
}
