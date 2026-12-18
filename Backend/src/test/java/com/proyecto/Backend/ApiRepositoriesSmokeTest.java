package com.proyecto.Backend;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.Backend.models.MenuModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.proyecto.Backend.repository.DdevolRepo;
import com.proyecto.Backend.repository.DprestamoRepo;
import com.proyecto.Backend.repository.EjemplaresRepo;
import com.proyecto.Backend.repository.MenuRepo;
import com.proyecto.Backend.repository.MdevolRepo;
import com.proyecto.Backend.repository.MprestamoRepo;
import com.proyecto.Backend.repository.RolesRepo;
import com.proyecto.Backend.repository.TextosRepo;
import com.proyecto.Backend.repository.TipoTexRepo;

@SpringBootTest
class ApiRepositoriesSmokeTest {

    @Autowired private TextosRepo textosRepo;
    @Autowired private EjemplaresRepo ejemplaresRepo;
    @Autowired private MprestamoRepo mprestamoRepo;
    @Autowired private MdevolRepo mdevolRepo;
    @Autowired private DprestamoRepo dprestamoRepo;
    @Autowired private DdevolRepo ddevolRepo;
    @Autowired private RolesRepo rolesRepo;
    @Autowired private MenuRepo menuRepo;
    @Autowired private TipoTexRepo tipoTexRepo;

    @Test
    void apiRepositoryQueriesMatchTheConfiguredDatabaseSchema() {
        assertDoesNotThrow(() -> textosRepo.findByEstado(1));
        assertDoesNotThrow(() -> ejemplaresRepo.findByEstado(1));
        assertDoesNotThrow(() -> mprestamoRepo.findByUsuario_Username("__api_smoke_test__"));
        assertDoesNotThrow(() -> mdevolRepo.findByUsuario_UsernameAndEstado("__api_smoke_test__", 1));
        assertDoesNotThrow(() -> dprestamoRepo.findByMprestamo_CodpAndEstado(-1, 1));
        assertDoesNotThrow(() -> ddevolRepo.findByMdevol_Codd(-1));
        assertDoesNotThrow(() -> tipoTexRepo.findByCodt_CodtAndCodtipo_Codtipo(-1, -1));
        assertDoesNotThrow(() -> tipoTexRepo.findByCodt_Codt(-1));
        assertDoesNotThrow(() -> menuRepo.findAllWithProcesos());
        assertDoesNotThrow(() -> menuRepo.getProc(-1));
        assertDoesNotThrow(() -> rolesRepo.getMenus(-1));
    }

    @Test
    @Transactional
    void databaseGeneratesMenuCodeWhenItIsOmitted() {
        MenuModel menu = new MenuModel();
        menu.setNombre("menu-id-generation-test");
        menu.setEstado(1);
        menu.setProcesos(List.of());
        menu.setRoles(List.of());

        assertNotNull(menuRepo.saveAndFlush(menu).getCodm());
    }
}
