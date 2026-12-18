package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.Backend.models.EjemplaresModel;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EjemplaresRepo extends JpaRepository<EjemplaresModel, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM EjemplaresModel e WHERE e.codinv = :codinv")
    Optional<EjemplaresModel> findByIdForUpdate(@Param("codinv") Integer codinv);

    List<EjemplaresModel> findByTexto_Codt(Integer codt);
    List<EjemplaresModel> findByTexto_CodtAndEstado(Integer codt, Integer estado);
    List<EjemplaresModel> findByDisponible(Integer disponible);
    List<EjemplaresModel> findByEstado(Integer estado);
    List<EjemplaresModel> findByEstadoAndDisponible(Integer estado, Integer disponible);
}
