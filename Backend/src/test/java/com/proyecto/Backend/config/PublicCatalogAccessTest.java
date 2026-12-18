package com.proyecto.Backend.config;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.proyecto.Backend.services.AreasService;
import com.proyecto.Backend.services.AutoresService;
import com.proyecto.Backend.services.EditorialService;
import com.proyecto.Backend.services.TextosService;
import com.proyecto.Backend.services.TiposService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PublicCatalogAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TextosService textosService;

    @MockitoBean
    private AreasService areasService;

    @MockitoBean
    private AutoresService autoresService;

    @MockitoBean
    private EditorialService editorialService;

    @MockitoBean
    private TiposService tiposService;

    @Test
    void guestCanUseCatalogSearchAndFilterEndpoints() throws Exception {
        given(textosService.searchByTitulo(null, null)).willReturn(List.of());
        given(textosService.searchDigitalTexts(null, null, null, null, null)).willReturn(List.of());
        given(areasService.getAreas()).willReturn(List.of());
        given(autoresService.getAllAutores()).willReturn(List.of());
        given(editorialService.getEditoriales()).willReturn(List.of());
        given(tiposService.getTipos()).willReturn(List.of());

        mockMvc.perform(get("/textos/buscar"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/digitales/buscar"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/areas"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/autores/autores"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/editorial/editoriales"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/tipos/tipos"))
                .andExpect(status().isOk());
    }

    @Test
    void guestMustAuthenticateBeforeViewingDigitalDocument() throws Exception {
        mockMvc.perform(get("/digitales/1"))
                .andExpect(status().isForbidden());
    }
}
