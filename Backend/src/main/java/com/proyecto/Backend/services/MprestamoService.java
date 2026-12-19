package com.proyecto.Backend.services;

import java.util.List;
import java.util.HashSet;
import java.util.Comparator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.Backend.models.MprestamoModel;
import com.proyecto.Backend.models.Dprestamo;
import com.proyecto.Backend.models.EjemplaresModel;
import com.proyecto.Backend.models.Dto.PrestamoRequestDTO;
import com.proyecto.Backend.models.Dto.PrestamoResponseDTO;
import com.proyecto.Backend.repository.DatosRepo;
import com.proyecto.Backend.repository.DprestamoRepo;
import com.proyecto.Backend.repository.EjemplaresRepo;
import com.proyecto.Backend.repository.MprestamoRepo;
import com.proyecto.Backend.repository.UsuariosRepo;

@Service 
public class MprestamoService {
    
    @Autowired 
    private MprestamoRepo mprestamoRepo;

    @Autowired
    private DprestamoRepo dprestamoRepo;

    @Autowired
    private EjemplaresRepo ejemplaresRepo;

    @Autowired
    private DatosRepo datosRepo;

    @Autowired
    private UsuariosRepo usuariosRepo;

    @Transactional(readOnly = true)
    public List<PrestamoResponseDTO> getMprestamoRepo(String username) {
        return mprestamoRepo.findByUsuario_Username(username).stream()
                .map(PrestamoResponseDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PrestamoResponseDTO getMprestamoRepoById(Integer id, String username) {
        return mprestamoRepo.findByCodpAndUsuario_Username(id, username)
                .map(PrestamoResponseDTO::from)
                .orElse(null);
    }

    @Transactional
    public PrestamoResponseDTO anularPrestamo(Integer id, String username) {
        MprestamoModel prestamo = mprestamoRepo.findByCodpAndUsuario_Username(id, username).orElse(null);
        if (prestamo == null) {
            return null;
        }
        if (prestamo.getEstado() == null || prestamo.getEstado() != 1) {
            throw new IllegalStateException("El prestamo ya esta anulado");
        }

        List<Dprestamo> pendientes = dprestamoRepo.findByMprestamo_CodpAndEstado(id, 1).stream()
                .sorted(Comparator.comparing(detalle -> detalle.getEjemplar().getCodinv()))
                .toList();
        if (pendientes.isEmpty()) {
            throw new IllegalStateException("No quedan ejemplares pendientes para anular");
        }
        for (Dprestamo detalle : pendientes) {
            EjemplaresModel ejemplar = ejemplaresRepo.findByIdForUpdate(detalle.getEjemplar().getCodinv())
                    .orElseThrow(() -> new IllegalArgumentException("El ejemplar ya no existe"));
            detalle.setEjemplar(ejemplar);
            if (ejemplar.getEstado() == null || ejemplar.getEstado() != 1
                    || ejemplar.getDisponible() == null || ejemplar.getDisponible() != 0) {
                throw new IllegalStateException(
                        "No se puede anular: el ejemplar " + ejemplar.getCodinv() + " ya no esta prestado");
            }
        }
        for (Dprestamo detalle : pendientes) {
            detalle.getEjemplar().setDisponible(1);
            ejemplaresRepo.save(detalle.getEjemplar());
            detalle.setEstado(0);
            dprestamoRepo.save(detalle);
        }
        prestamo.setEstado(0);
        return PrestamoResponseDTO.from(mprestamoRepo.save(prestamo));
    }

    @Transactional
    public PrestamoResponseDTO crearPrestamo(PrestamoRequestDTO request, String username) {
        if (request.getCodigosInventario() == null || request.getCodigosInventario().isEmpty()) {
            throw new IllegalArgumentException("Debe incluir al menos un ejemplar");
        }
        if (request.getCi() == null) {
            throw new IllegalArgumentException("Debe indicar el CI del prestatario");
        }
        if (new HashSet<>(request.getCodigosInventario()).size() != request.getCodigosInventario().size()) {
            throw new IllegalArgumentException("No se permiten ejemplares duplicados");
        }

        MprestamoModel prestamo = new MprestamoModel();
        prestamo.setFecha(request.getFecha() == null ? new java.util.Date() : request.getFecha());
        prestamo.setFini(request.getFini());
        prestamo.setFfin(request.getFfin());
        prestamo.setTipopres(request.getTipopres());
        prestamo.setEstado(1);
        prestamo.setCi(datosRepo.findById(request.getCi())
                .orElseThrow(() -> new IllegalArgumentException("No existe el prestatario indicado")));
        prestamo.setUsuario(usuariosRepo.findById(username)
                .orElseThrow(() -> new IllegalArgumentException("No existe el usuario autenticado")));

        List<EjemplaresModel> ejemplares = request.getCodigosInventario().stream()
                .sorted(Comparator.naturalOrder())
                .map(codinv -> ejemplaresRepo.findByIdForUpdate(codinv)
                        .orElseThrow(() -> new IllegalArgumentException("El ejemplar " + codinv + " no existe")))
                .toList();
        for (EjemplaresModel ejemplar : ejemplares) {
            if (ejemplar.getEstado() == null || ejemplar.getEstado() != 1
                    || ejemplar.getDisponible() == null || ejemplar.getDisponible() != 1) {
                throw new IllegalStateException("El ejemplar " + ejemplar.getCodinv() + " no esta disponible");
            }
        }
        prestamo = mprestamoRepo.save(prestamo);

        for (EjemplaresModel ejemplar : ejemplares) {
            ejemplar.setDisponible(0);
            ejemplaresRepo.save(ejemplar);

            Dprestamo detalle = new Dprestamo();
            detalle.setEstado(1);
            detalle.setEjemplar(ejemplar);
            detalle.setMprestamo(prestamo);
            dprestamoRepo.save(detalle);
        }
        prestamo.setDprestamos(dprestamoRepo.findByMprestamo_Codp(prestamo.getCodp()));
        return PrestamoResponseDTO.from(prestamo);
    }
}
