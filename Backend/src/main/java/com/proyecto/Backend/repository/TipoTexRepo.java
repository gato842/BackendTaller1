package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import com.proyecto.Backend.models.TipoTex;

public interface TipoTexRepo extends JpaRepository<TipoTex, Integer> {
    Optional<TipoTex> findByCodt_CodtAndCodtipo_Codtipo(Integer codt, Integer codtipo);
}
