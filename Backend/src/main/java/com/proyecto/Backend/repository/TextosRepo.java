package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.Backend.models.TextosModel;
import java.util.List;

public interface TextosRepo extends JpaRepository<TextosModel, Integer> {
    List<TextosModel> findByTituloContainingIgnoreCase(String titulo);
    List<TextosModel> findByEstado(Integer estado);
    List<TextosModel> findByTituloContainingIgnoreCaseAndEstado(String titulo, Integer estado);
}
