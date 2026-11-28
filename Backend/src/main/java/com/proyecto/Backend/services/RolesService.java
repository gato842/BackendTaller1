package com.proyecto.Backend.services;

import java.util.List;
import java.util.ArrayList;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.RolesModel;
import com.proyecto.Backend.models.ProcesosModel;
import com.proyecto.Backend.models.Usuario;
import com.proyecto.Backend.models.Dto.MenuResponseDTO;
import com.proyecto.Backend.models.Dto.ProcesoResponseDTO;
import com.proyecto.Backend.models.Dto.RolDto;
import com.proyecto.Backend.repository.MenuRepo;
import com.proyecto.Backend.repository.RolesRepo;
import com.proyecto.Backend.repository.UsuariosRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class RolesService {

    private final RolesRepo rolrepo;
    private final MenuRepo menuRepo;
    private final UsuariosRepo usuariosRepo;

    public List<RolesModel> get(Integer estado){
        return estado == null ? rolrepo.findAll() : rolrepo.findByEstado(estado);
    }

    public RolesModel getById(Integer id){
        return rolrepo.findById(id).orElse(null);
    }

    @Transactional
    public RolesModel create(RolDto request) {
        RolesModel role = new RolesModel();
        role.setNombre(request.getNombre().trim());
        role.setEstado(1);
        return rolrepo.save(role);
    }

    @Transactional
    public RolesModel update(Integer id, RolDto request) {
        RolesModel role = rolrepo.findById(id).orElse(null);
        if (role == null) {
            return null;
        }
        role.setNombre(request.getNombre().trim());
        return rolrepo.save(role);
    }

    @Transactional
    public RolesModel updateEstado(Integer id, Integer estado) {
        RolesModel role = rolrepo.findById(id).orElse(null);
        if (role == null) {
            return null;
        }
        role.setEstado(estado);
        return rolrepo.save(role);
    }

    @Transactional
    public boolean delete(Integer id) {
        RolesModel role = rolrepo.findById(id).orElse(null);
        if (role == null) {
            return false;
        }
        role.setEstado(0);
        rolrepo.save(role);
        return true;
    }

    @Transactional
    public List<MenuResponseDTO> assignMenus(Integer roleId, List<Integer> menuIds) {
        RolesModel role = rolrepo.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("No existe el rol " + roleId));
        if (role.getEstado() == null || role.getEstado() != 1) {
            throw new IllegalArgumentException("Solo se pueden modificar asignaciones de roles activos");
        }
        List<MenuModel> menus = menuRepo.findAll();
        List<Integer> requestedIds = menuIds == null ? List.of() : menuIds.stream().distinct().toList();
        List<MenuModel> requestedMenus = menuRepo.findAllById(requestedIds);
        if (requestedMenus.size() != requestedIds.size()) {
            throw new IllegalArgumentException("Uno o mas menus no existen");
        }
        if (requestedMenus.stream().anyMatch(menu -> menu.getEstado() == null || menu.getEstado() != 1)) {
            throw new IllegalArgumentException("Solo se pueden asignar menus activos");
        }

        for (MenuModel menu : menus) {
            List<RolesModel> assignedRoles = menu.getRoles() == null
                    ? new ArrayList<>()
                    : new ArrayList<>(menu.getRoles());
            assignedRoles.removeIf(assigned -> assigned.getCodr().equals(roleId));
            if (requestedIds.contains(menu.getCodm())) {
                assignedRoles.add(role);
            }
            menu.setRoles(assignedRoles);
        }
        menuRepo.saveAll(menus);
        return getMenusRol(roleId);
    }

    @Transactional
    public List<RolDto> assignRolesToUser(String username, List<Integer> roleIds) {
        Usuario user = usuariosRepo.findById(username)
                .orElseThrow(() -> new IllegalArgumentException("No existe el usuario " + username));
        List<Integer> requestedIds = roleIds == null ? List.of() : roleIds.stream().distinct().toList();
        List<RolesModel> roles = rolrepo.findAllById(requestedIds);
        if (roles.size() != requestedIds.size()) {
            throw new IllegalArgumentException("Uno o mas roles no existen");
        }
        if (roles.stream().anyMatch(role -> role.getEstado() == null || role.getEstado() != 1)) {
            throw new IllegalArgumentException("Solo se pueden asignar roles activos");
        }
        user.setRoles(roles);
        usuariosRepo.save(user);
        return roles.stream()
                .map(role -> new RolDto(role.getCodr(), role.getNombre(), role.getEstado()))
                .toList();
    }

    public List<MenuResponseDTO> getMenusRol(Integer idrol){
        RolesModel role = rolrepo.findById(idrol).orElse(null);
        if (role == null || role.getEstado() == null || role.getEstado() != 1) {
            return List.of();
        }
        return rolrepo.getMenus(idrol).stream()
                .filter(menu -> menu.getEstado() != null && menu.getEstado() == 1)
                .map(menu -> new MenuResponseDTO(
                        menu.getCodm(),
                        menu.getNombre(),
                        menu.getEstado(),
                        menu.getProcesos().stream()
                                .filter(proceso -> proceso.getEstado() != null && proceso.getEstado() == 1)
                                .map(this::toProcesoResponse)
                                .toList()
                ))
                .toList();
    }

    private ProcesoResponseDTO toProcesoResponse(ProcesosModel proceso) {
        return new ProcesoResponseDTO(
                proceso.getCodp(),
                proceso.getNombre(),
                proceso.getEnlace(),
                proceso.getEstado()
        );
    }

    public List getMenus(Integer idrol){
        RolesModel rol = rolrepo.findById(idrol).orElse(null);
        if (rol == null|| rol.getMenus() == null) {
            return List.of(); // o lanzar una excepción, según tu preferencia
        }

        
        return rol.getMenus().stream()
                .map(MenuModel::getNombre)
                .toList();
    }
}
