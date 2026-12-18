package com.proyecto.Backend.models.Dto;

import java.util.List;

import com.proyecto.Backend.models.Ddevol;
import com.proyecto.Backend.models.MdevolModel;
import com.proyecto.Backend.models.MprestamoModel;

public record DevolucionResponseDTO(
        Integer codd,
        java.util.Date fecha,
        Integer estado,
        PrestamoReferencia mprestamo,
        PrestamoResponseDTO.UsuarioResumen usuario,
        List<DetalleDevolucion> detalles) {

    public static DevolucionResponseDTO from(MdevolModel devolucion) {
        MprestamoModel prestamo = devolucion.getMprestamo();
        return new DevolucionResponseDTO(
                devolucion.getCodd(),
                devolucion.getFecha(),
                devolucion.getEstado(),
                prestamo == null
                        ? null
                        : new PrestamoReferencia(prestamo.getCodp(), PrestamoResponseDTO.datosResumen(prestamo.getCi())),
                PrestamoResponseDTO.usuarioResumen(devolucion.getUsuario()),
                devolucion.getDetalles() == null
                        ? List.of()
                        : devolucion.getDetalles().stream().map(DetalleDevolucion::from).toList());
    }

    public record PrestamoReferencia(Integer codp, PrestamoResponseDTO.DatosResumen ci) {
    }

    public record DetalleDevolucion(
            Integer coddv,
            PrestamoResponseDTO.EjemplarResumen ejemplar) {
        private static DetalleDevolucion from(Ddevol detalle) {
            return new DetalleDevolucion(
                    detalle.getCoddv(),
                    PrestamoResponseDTO.ejemplarResumen(detalle.getEjemplar()));
        }
    }
}
