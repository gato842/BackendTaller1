package com.proyecto.Backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.proyecto.Backend.models.TelefonosModel;


public interface TelefonosRepo extends JpaRepository<TelefonosModel, Integer> {
    List<TelefonosModel> findAllByPersona_Codper(Integer codper);
    TelefonosModel findFirstByPersona_CodperOrderByNumeroAsc(Integer codper);
}
