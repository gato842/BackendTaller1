package com.proyecto.Backend.services;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.Backend.models.Dto.MenuRequestDTO;
import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.ProcesosModel;
import com.proyecto.Backend.models.Dto.MenuResponseDTO;
import com.proyecto.Backend.models.Dto.ProcesoResponseDTO;
import com.proyecto.Backend.repository.MenuRepo;
import com.proyecto.Backend.repository.ProcesosRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenusService {
    
    private final MenuRepo menurepo;
    private final ProcesosRepo procesosRepo;

    public List<MenuResponseDTO> get(Integer estado){
        return menurepo.findAllWithProcesos().stream()
                .filter(menu -> estado == null || Objects.equals(menu.getEstado(), estado))
                .map(this::toResponse)
                .toList();
    }
    public MenuResponseDTO getById(Integer id){
        return menurepo.findByIdWithProcesos(id)
                .map(this::toResponse)
                .orElse(null);
    }

    public List<ProcesoResponseDTO> getProcesos(Integer codm){
        return menurepo.getProc(codm).stream()
                .filter(proceso -> proceso.getEstado() != null && proceso.getEstado() == 1)
                .map(this::toProcesoResponse)
                .toList();
    }

    @Transactional
    public MenuResponseDTO create(MenuRequestDTO request) {
        if (request.codm() == null) {
            throw new IllegalArgumentException("El codigo del menu es obligatorio");
        }
        MenuModel menu = new MenuModel();
        menu.setCodm(request.codm());
        menu.setNombre(request.nombre().trim());
        menu.setEstado(1);
        menu.setProcesos(List.of());
        menu.setRoles(List.of());
        return toResponse(menurepo.save(menu));
    }

    @Transactional
    public MenuResponseDTO update(Integer id, MenuRequestDTO request) {
        MenuModel menu = menurepo.findById(id).orElse(null);
        if (menu == null) {
            return null;
        }
        menu.setNombre(request.nombre().trim());
        return toResponse(menurepo.save(menu));
    }

    @Transactional
    public MenuResponseDTO updateEstado(Integer id, Integer estado) {
        MenuModel menu = menurepo.findById(id).orElse(null);
        if (menu == null) {
            return null;
        }
        menu.setEstado(estado);
        return toResponse(menurepo.save(menu));
    }

    @Transactional
    public boolean delete(Integer id) {
        MenuModel menu = menurepo.findById(id).orElse(null);
        if (menu == null) {
            return false;
        }
        menu.setEstado(0);
        menurepo.save(menu);
        return true;
    }

    @Transactional
    public MenuResponseDTO assignProcesses(Integer id, List<Integer> processIds) {
        MenuModel menu = menurepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe el menu " + id));
        List<Integer> requestedIds = processIds == null ? List.of() : processIds.stream().distinct().toList();
        List<ProcesosModel> processes = procesosRepo.findAllById(requestedIds);
        if (processes.size() != requestedIds.size()) {
            throw new IllegalArgumentException("Uno o mas procesos no existen");
        }
        if (processes.stream().anyMatch(process -> process.getEstado() == null || process.getEstado() != 1)) {
            throw new IllegalArgumentException("Solo se pueden asignar procesos activos");
        }
        menu.setProcesos(processes);
        return toResponse(menurepo.save(menu));
    }

    private MenuResponseDTO toResponse(MenuModel menu) {
        return new MenuResponseDTO(
                menu.getCodm(),
                menu.getNombre(),
                menu.getEstado(),
                menu.getProcesos().stream()
                        .filter(proceso -> proceso.getEstado() != null && proceso.getEstado() == 1)
                        .map(this::toProcesoResponse)
                        .toList()
        );
    }

    private ProcesoResponseDTO toProcesoResponse(ProcesosModel proceso) {
        return new ProcesoResponseDTO(
                proceso.getCodp(),
                proceso.getNombre(),
                proceso.getEnlace(),
                proceso.getEstado()
        );
    }
}
