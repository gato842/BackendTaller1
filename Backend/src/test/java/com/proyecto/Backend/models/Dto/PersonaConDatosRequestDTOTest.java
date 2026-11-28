package com.proyecto.Backend.models.Dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class PersonaConDatosRequestDTOTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void acceptsMultiplePhonesInPersonaRequestJson() throws Exception {
        String json = """
            {
              "persona": {
                "nombre": "Ana",
                "ap": "Perez",
                "am": "Lopez",
                "genero": "F",
                "tipoper": "A"
              },
              "ci": 123456,
              "telefonos": [70000001, 70000002, 70000003]
            }
            """;

        PersonaConDatosRequestDTO request =
            objectMapper.readValue(json, PersonaConDatosRequestDTO.class);

        assertEquals(123456, request.ci());
        assertEquals(3, request.telefonos().size());
    }

    @Test
    void acceptsPersonaRequestJsonWithoutPhones() throws Exception {
        String json = """
            {
              "persona": {
                "nombre": "Ana",
                "ap": "Perez",
                "am": "Lopez",
                "genero": "F",
                "tipoper": "P"
              },
              "ci": 123456,
              "telefonos": []
            }
            """;

        PersonaConDatosRequestDTO request =
            objectMapper.readValue(json, PersonaConDatosRequestDTO.class);

        assertEquals(123456, request.ci());
        assertEquals(0, request.telefonos().size());
    }

    @Test
    void acceptsPersonaRequestJsonWithNullPhones() throws Exception {
        String json = """
            {
              "persona": {
                "nombre": "Ana",
                "ap": "Perez",
                "am": "Lopez",
                "genero": "F",
                "tipoper": "P"
              },
              "ci": 123456,
              "telefonos": null
            }
            """;

        PersonaConDatosRequestDTO request =
            objectMapper.readValue(json, PersonaConDatosRequestDTO.class);

        assertNull(request.telefonos());
    }
}
