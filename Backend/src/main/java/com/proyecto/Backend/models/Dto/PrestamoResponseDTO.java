package com.proyecto.Backend.models.Dto;

import java.util.List;

import com.proyecto.Backend.models.DatosModel;
import com.proyecto.Backend.models.Dprestamo;
import com.proyecto.Backend.models.EjemplaresModel;
import com.proyecto.Backend.models.MprestamoModel;
import com.proyecto.Backend.models.PersonaModel;
import com.proyecto.Backend.models.TextosModel;
import com.proyecto.Backend.models.Usuario;

public record PrestamoResponseDTO(
        Integer codp,
        java.util.Date fecha,
        java.util.Date fini,
        java.util.Date ffin,
        Integer tipopres,
        Integer estado,
        UsuarioResumen usuario,
        DatosResumen ci,
        List<DetallePrestamo> dprestamos) {

    public static PrestamoResponseDTO from(MprestamoModel prestamo) {
        return new PrestamoResponseDTO(
                prestamo.getCodp(),
                prestamo.getFecha(),
                prestamo.getFini(),
                prestamo.getFfin(),
                prestamo.getTipopres(),
                prestamo.getEstado(),
                usuarioResumen(prestamo.getUsuario()),
                datosResumen(prestamo.getCi()),
                prestamo.getDprestamos() == null
                        ? List.of()
                        : prestamo.getDprestamos().stream().map(DetallePrestamo::from).toList());
    }

    static UsuarioResumen usuarioResumen(Usuario usuario) {
        return usuario == null ? null : new UsuarioResumen(usuario.getUsername());
    }

    static DatosResumen datosResumen(DatosModel datos) {
        if (datos == null) {
            return null;
        }
        PersonaModel persona = datos.getPersona();
        return new DatosResumen(
                datos.getCi(),
                persona == null ? null : new PersonaResumen(
                        persona.getCodper(), persona.getNombre(), persona.getAp(), persona.getAm()));
    }

    static EjemplarResumen ejemplarResumen(EjemplaresModel ejemplar) {
        if (ejemplar == null) {
            return null;
        }
        TextosModel texto = ejemplar.getTexto();
        return new EjemplarResumen(
                ejemplar.getCodinv(),
                ejemplar.getEstado(),
                ejemplar.getDisponible(),
                texto == null ? null : new TextoResumen(texto.getCodt(), texto.getTitulo(), texto.getIsbn()));
    }

    public record UsuarioResumen(String username) {
    }

    public record PersonaResumen(Integer codper, String nombre, String ap, String am) {
    }

    public record DatosResumen(Integer ci, PersonaResumen persona) {
    }

    public record TextoResumen(Integer codt, String titulo, String isbn) {
    }

    public record EjemplarResumen(Integer codinv, Integer estado, Integer disponible, TextoResumen texto) {
    }

    public record DetallePrestamo(Integer coddp, Integer estado, EjemplarResumen ejemplar) {
        private static DetallePrestamo from(Dprestamo detalle) {
            return new DetallePrestamo(
                    detalle.getCoddp(),
                    detalle.getEstado(),
                    ejemplarResumen(detalle.getEjemplar()));
        }
    }
}
