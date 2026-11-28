package com.proyecto.Backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.proyecto.Backend.models.EjemplaresModel;
import com.proyecto.Backend.repository.EjemplaresRepo;

@Service
public class EjemplaresService {
    

    @Autowired 
    private EjemplaresRepo ejemplaresRepo;

    public List<EjemplaresModel> getEjemplaresRepo() {
        return ejemplaresRepo.findAll();
    }

    public EjemplaresModel saveEjemplaresRepo(EjemplaresModel ejemplares) {
        if (ejemplares.getEstado() == null) {
            ejemplares.setEstado(1);
        }
        if (ejemplares.getDisponible() == null) {
            ejemplares.setDisponible(1);
        }
        return ejemplaresRepo.save(ejemplares);
    }

    public EjemplaresModel getEjemplaresRepoById(Integer id) {
        return ejemplaresRepo.findById(id).orElse(null);
    }

    public void deleteEjemplaresRepo(Integer id) {
        EjemplaresModel ejemplar = ejemplaresRepo.findById(id).orElse(null);
        if (ejemplar != null) {
            if (ejemplar.getDisponible() == null || ejemplar.getDisponible() != 1) {
                throw new IllegalStateException("No se puede dar de baja un ejemplar prestado");
            }
            ejemplar.setEstado(0);
            ejemplaresRepo.save(ejemplar);
        }
    }

    public EjemplaresModel updateEjemplaresRepo(Integer id, EjemplaresModel cambios) {
        EjemplaresModel actual = ejemplaresRepo.findById(id).orElse(null);
        if (actual == null) {
            return null;
        }
        actual.setTexto(cambios.getTexto());
        actual.setAnula(cambios.getAnula());
        actual.setRegistra(cambios.getRegistra());
        return ejemplaresRepo.save(actual);
    }

    public EjemplaresModel updateEstado(Integer id, Integer estado) {
        EjemplaresModel ejemplar = ejemplaresRepo.findById(id).orElse(null);
        if (ejemplar == null) {
            return null;
        }
        if (estado == 0 && (ejemplar.getDisponible() == null || ejemplar.getDisponible() != 1)) {
            throw new IllegalStateException("No se puede dar de baja un ejemplar prestado");
        }
        ejemplar.setEstado(estado);
        return ejemplaresRepo.save(ejemplar);
    }

    public List<EjemplaresModel> getEjemplaresRepo(Integer estado) {
        return estado == null ? ejemplaresRepo.findAll() : ejemplaresRepo.findByEstado(estado);
    }

    public List<EjemplaresModel> getByTexto(Integer codt, Integer estado) {
        return estado == null
                ? ejemplaresRepo.findByTexto_Codt(codt)
                : ejemplaresRepo.findByTexto_CodtAndEstado(codt, estado);
    }

    public List<EjemplaresModel> getByDisponible(Integer disponible) {
        return ejemplaresRepo.findByEstadoAndDisponible(1, disponible);
    }

}
