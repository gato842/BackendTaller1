package com.proyecto.Backend.models.Dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.proyecto.Backend.models.DatosModel;
import com.proyecto.Backend.models.Ddevol;
import com.proyecto.Backend.models.Dprestamo;
import com.proyecto.Backend.models.EjemplaresModel;
import com.proyecto.Backend.models.MdevolModel;
import com.proyecto.Backend.models.MprestamoModel;
import com.proyecto.Backend.models.PersonaModel;
import com.proyecto.Backend.models.TextosModel;
import com.proyecto.Backend.models.Usuario;

class LoanResponseDTOTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void serializesLoanAndReturnDetailsWithoutEntityCyclesOrCredentials() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setUsername("operador");
        usuario.setPassword("must-not-be-returned");

        PersonaModel persona = new PersonaModel();
        persona.setCodper(7);
        persona.setNombre("Ana");
        persona.setAp("Perez");
        DatosModel datos = new DatosModel();
        datos.setCi(123);
        datos.setPersona(persona);

        TextosModel texto = new TextosModel();
        texto.setCodt(22);
        texto.setTitulo("Libro");
        texto.setIsbn("ISBN-1");
        EjemplaresModel ejemplar = new EjemplaresModel();
        ejemplar.setCodinv(31);
        ejemplar.setEstado(1);
        ejemplar.setDisponible(1);
        ejemplar.setTexto(texto);

        MprestamoModel prestamo = new MprestamoModel();
        prestamo.setCodp(12);
        prestamo.setUsuario(usuario);
        prestamo.setCi(datos);
        Dprestamo detallePrestamo = new Dprestamo();
        detallePrestamo.setCoddp(41);
        detallePrestamo.setEstado(0);
        detallePrestamo.setEjemplar(ejemplar);
        detallePrestamo.setMprestamo(prestamo);
        prestamo.setDprestamos(List.of(detallePrestamo));

        JsonNode loanJson = objectMapper.readTree(
                objectMapper.writeValueAsString(PrestamoResponseDTO.from(prestamo)));
        assertEquals(12, loanJson.get("codp").asInt());
        assertEquals(123, loanJson.get("ci").get("ci").asInt());
        assertEquals("Ana", loanJson.get("ci").get("persona").get("nombre").asText());
        assertEquals(31, loanJson.get("dprestamos").get(0).get("ejemplar").get("codinv").asInt());
        assertEquals("Libro", loanJson.get("dprestamos").get(0).get("ejemplar").get("texto").get("titulo").asText());
        assertEquals("ISBN-1", loanJson.get("dprestamos").get(0).get("ejemplar").get("texto").get("isbn").asText());
        assertTrue(loanJson.get("usuario").has("username"));
        assertFalse(loanJson.toString().contains("authorities"));
        assertFalse(loanJson.toString().contains("must-not-be-returned"));

        MdevolModel devolucion = new MdevolModel();
        devolucion.setCodd(5);
        devolucion.setMprestamo(prestamo);
        devolucion.setUsuario(usuario);
        Ddevol detalleDevolucion = new Ddevol();
        detalleDevolucion.setCoddv(9);
        detalleDevolucion.setEjemplar(ejemplar);
        detalleDevolucion.setMdevol(devolucion);
        devolucion.setDetalles(List.of(detalleDevolucion));

        JsonNode returnJson = objectMapper.readTree(
                objectMapper.writeValueAsString(DevolucionResponseDTO.from(devolucion)));
        assertEquals(5, returnJson.get("codd").asInt());
        assertEquals(12, returnJson.get("mprestamo").get("codp").asInt());
        assertEquals(31, returnJson.get("detalles").get(0).get("ejemplar").get("codinv").asInt());
        assertFalse(returnJson.toString().contains("authorities"));
        assertFalse(returnJson.toString().contains("must-not-be-returned"));
    }
}
