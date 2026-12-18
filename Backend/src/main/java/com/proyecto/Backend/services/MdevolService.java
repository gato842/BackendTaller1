package com.proyecto.Backend.services;

import java.util.List;
import java.util.HashSet;
import java.util.Comparator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.Backend.models.MdevolModel;
import com.proyecto.Backend.models.Ddevol;
import com.proyecto.Backend.models.Dprestamo;
import com.proyecto.Backend.models.EjemplaresModel;
import com.proyecto.Backend.models.MprestamoModel;
import com.proyecto.Backend.models.Dto.DevolucionRequestDTO;
import com.proyecto.Backend.models.Dto.DevolucionResponseDTO;
import com.proyecto.Backend.repository.DdevolRepo;
import com.proyecto.Backend.repository.DprestamoRepo;
import com.proyecto.Backend.repository.EjemplaresRepo;
import com.proyecto.Backend.repository.MdevolRepo;
import com.proyecto.Backend.repository.MprestamoRepo;
import com.proyecto.Backend.repository.UsuariosRepo;

@Service 
public class MdevolService {
    
    @Autowired
    private MdevolRepo mdevolRepo;

    @Autowired
    private DdevolRepo ddevolRepo;

    @Autowired
    private DprestamoRepo dprestamoRepo;

    @Autowired
    private EjemplaresRepo ejemplaresRepo;

    @Autowired
    private MprestamoRepo mprestamoRepo;

    @Autowired
    private UsuariosRepo usuariosRepo;

    @Transactional(readOnly = true)
    public List<DevolucionResponseDTO> getMdevolRepo(String username, Integer estado) {
        List<MdevolModel> devoluciones = estado == null
                ? mdevolRepo.findByUsuario_Username(username)
                : mdevolRepo.findByUsuario_UsernameAndEstado(username, estado);
        return devoluciones.stream().map(DevolucionResponseDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public DevolucionResponseDTO getMdevolRepoById(Integer id, String username) {
        return mdevolRepo.findByCoddAndUsuario_Username(id, username)
                .map(DevolucionResponseDTO::from)
                .orElse(null);
    }

    @Transactional
    public DevolucionResponseDTO crearDevolucion(DevolucionRequestDTO request, String username) {
        if (request.getCodigosInventario() == null || request.getCodigosInventario().isEmpty()) {
            throw new IllegalArgumentException("Debe incluir al menos un ejemplar");
        }
        if (request.getCodp() == null) {
            throw new IllegalArgumentException("Debe indicar el prestamo de origen");
        }
        if (new HashSet<>(request.getCodigosInventario()).size() != request.getCodigosInventario().size()) {
            throw new IllegalArgumentException("No se permiten ejemplares duplicados");
        }
        MprestamoModel prestamo = mprestamoRepo.findByCodpAndUsuario_Username(request.getCodp(), username)
                .orElseThrow(() -> new IllegalArgumentException("El prestamo no existe para el usuario autenticado"));
        if (prestamo.getEstado() == null || prestamo.getEstado() != 1) {
            throw new IllegalStateException("El prestamo no esta activo");
        }

        List<Dprestamo> detallesPrestamo = request.getCodigosInventario().stream()
                .sorted(Comparator.naturalOrder())
                .map(codinv -> dprestamoRepo.findByMprestamo_CodpAndEjemplar_CodinvAndEstado(
                                prestamo.getCodp(), codinv, 1)
                        .orElseThrow(() -> new IllegalStateException(
                                "El ejemplar " + codinv + " no esta pendiente de devolucion en este prestamo")))
                .toList();
        for (Dprestamo detalle : detallesPrestamo) {
            EjemplaresModel ejemplar = ejemplaresRepo.findByIdForUpdate(detalle.getEjemplar().getCodinv())
                    .orElseThrow(() -> new IllegalArgumentException("El ejemplar ya no existe"));
            detalle.setEjemplar(ejemplar);
            if (ejemplar.getEstado() == null || ejemplar.getEstado() != 1
                    || ejemplar.getDisponible() == null || ejemplar.getDisponible() != 0) {
                throw new IllegalStateException("El ejemplar " + ejemplar.getCodinv() + " no esta prestado");
            }
        }

        MdevolModel devolucion = new MdevolModel();
        devolucion.setFecha(request.getFecha() == null ? new java.util.Date() : request.getFecha());
        devolucion.setEstado(1);
        devolucion.setMprestamo(prestamo);
        devolucion.setUsuario(usuariosRepo.findById(username)
                .orElseThrow(() -> new IllegalArgumentException("No existe el usuario autenticado")));
        devolucion = mdevolRepo.save(devolucion);

        for (Dprestamo detallePrestamo : detallesPrestamo) {
            EjemplaresModel ejemplar = detallePrestamo.getEjemplar();
            ejemplar.setDisponible(1);
            ejemplaresRepo.save(ejemplar);
            detallePrestamo.setEstado(0);
            dprestamoRepo.save(detallePrestamo);

            Ddevol detalle = new Ddevol();
            detalle.setEjemplar(ejemplar);
            detalle.setMdevol(devolucion);
            ddevolRepo.save(detalle);
        }

        return DevolucionResponseDTO.from(mdevolRepo.findById(devolucion.getCodd()).orElse(devolucion));
    }

    @Transactional
    public DevolucionResponseDTO anularDevolucion(Integer id, String username) {
        MdevolModel devolucion = mdevolRepo.findByCoddAndUsuario_Username(id, username)
                .orElse(null);
        if (devolucion == null) {
            return null;
        }
        if (devolucion.getEstado() != 1) {
            throw new IllegalStateException("La devolucion ya esta anulada");
        }
        if (devolucion.getMprestamo() == null
                || devolucion.getMprestamo().getEstado() == null
                || devolucion.getMprestamo().getEstado() != 1) {
            throw new IllegalStateException("No se puede anular la devolucion de un prestamo anulado");
        }

        List<Ddevol> detalles = ddevolRepo.findByMdevol_Codd(id).stream()
                .sorted(Comparator.comparing(detalle -> detalle.getEjemplar().getCodinv()))
                .toList();
        if (detalles.isEmpty()) {
            throw new IllegalStateException("La devolucion no tiene ejemplares asociados");
        }
        List<Dprestamo> detallesPrestamo = detalles.stream()
                .map(detalle -> dprestamoRepo.findByMprestamo_CodpAndEjemplar_CodinvAndEstado(
                                devolucion.getMprestamo().getCodp(),
                                detalle.getEjemplar().getCodinv(),
                                0)
                        .orElseThrow(() -> new IllegalStateException(
                                "No se puede anular: el ejemplar ya tiene otro estado de prestamo")))
                .toList();

        for (Dprestamo detallePrestamo : detallesPrestamo) {
            EjemplaresModel ejemplar = ejemplaresRepo.findByIdForUpdate(detallePrestamo.getEjemplar().getCodinv())
                    .orElseThrow(() -> new IllegalArgumentException("El ejemplar ya no existe"));
            detallePrestamo.setEjemplar(ejemplar);
            if (ejemplar.getDisponible() == null || ejemplar.getDisponible() != 1) {
                throw new IllegalStateException(
                        "No se puede anular: el ejemplar " + ejemplar.getCodinv() + " ya esta ocupado");
            }
        }
        for (Dprestamo detallePrestamo : detallesPrestamo) {
            EjemplaresModel ejemplar = detallePrestamo.getEjemplar();
            ejemplar.setDisponible(0);
            ejemplaresRepo.save(ejemplar);
            detallePrestamo.setEstado(1);
            dprestamoRepo.save(detallePrestamo);
        }
        devolucion.setEstado(0);
        return DevolucionResponseDTO.from(mdevolRepo.save(devolucion));
    }
}
