package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.Backend.models.DatosModel;

import java.util.Optional;

public interface DatosRepo extends JpaRepository<DatosModel,Integer> {

    boolean existsByPersona_Codper(Integer codper);
    Optional<DatosModel> findByPersona_Codper(Integer codper);
}
