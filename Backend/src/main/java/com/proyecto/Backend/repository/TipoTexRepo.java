package com.proyecto.Backend.repository;

import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.Optional;

import com.proyecto.Backend.models.TipoTex;

public interface TipoTexRepo extends JpaRepository<TipoTex, Integer> {
    Optional<TipoTex> findByCodt_CodtAndCodtipo_Codtipo(Integer codt, Integer codtipo);
    List<TipoTex> findByCodt_Codt(Integer codt);

    @EntityGraph(attributePaths = "codtipo")
    List<TipoTex> findByCodt_CodtIn(Collection<Integer> codigosTexto);
}
