package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.Optional;

import com.proyecto.Backend.models.MprestamoModel;

public interface MprestamoRepo extends JpaRepository<MprestamoModel, Integer> {
    @EntityGraph(attributePaths = {
            "usuario",
            "ci",
            "ci.persona",
            "dprestamos",
            "dprestamos.ejemplar",
            "dprestamos.ejemplar.texto"
    })
    List<MprestamoModel> findByUsuario_Username(String username);

    @EntityGraph(attributePaths = {
            "usuario",
            "ci",
            "ci.persona",
            "dprestamos",
            "dprestamos.ejemplar",
            "dprestamos.ejemplar.texto"
    })
    Optional<MprestamoModel> findByCodpAndUsuario_Username(Integer codp, String username);
}
