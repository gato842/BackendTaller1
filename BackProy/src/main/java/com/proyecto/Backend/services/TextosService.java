package com.proyecto.Backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.proyecto.Backend.models.TipoTex;
import com.proyecto.Backend.models.TiposModel;
import com.proyecto.Backend.models.Dto.DigitalTextResponseDTO;
import com.proyecto.Backend.models.TextosModel;
import com.proyecto.Backend.repository.TextosRepo;
import com.proyecto.Backend.repository.TipoTexRepo;
import com.proyecto.Backend.repository.TiposRepo;

@Service 
public class TextosService {
    
    @Autowired 
    private TextosRepo textosRepo;

    @Autowired
    private TipoTexRepo tipoTexRepo;

    @Autowired
    private TiposRepo tiposRepo;
    public Iterable<TextosModel> getTextos() {
        return textosRepo.findAll();
    }

    public TextosModel saveTextos(TextosModel textos) {
        if (textos.getEstado() == null) {
            textos.setEstado(1);
        }
        return textosRepo.save(textos);
    }

    @Transactional
    public void deleteTextos(Integer id) {
        textosRepo.findById(id).ifPresent(texto -> {
            ensureNoLoanedCopies(texto);
            texto.setEstado(0);
            textosRepo.save(texto);
        });
    }

    public TextosModel getTextosById(Integer id) {
        return textosRepo.findById(id).orElse(null);
    }

    public TextosModel updateTextos(Integer id, TextosModel cambios) {
        TextosModel actual = textosRepo.findById(id).orElse(null);
        if (actual == null) {
            return null;
        }
        actual.setTitulo(cambios.getTitulo());
        actual.setResumen(cambios.getResumen());
        actual.setIsbn(cambios.getIsbn());
        actual.setEdicion(cambios.getEdicion());
        actual.setFechapub(cambios.getFechapub());
        actual.setAreas(cambios.getAreas());
        actual.setEditorial(cambios.getEditorial());
        actual.setAutores(cambios.getAutores());
        actual.setTipoTexes(cambios.getTipoTexes());
        return textosRepo.save(actual);
    }

    public Iterable<TextosModel> getTextos(Integer estado) {
        return estado == null ? textosRepo.findAll() : textosRepo.findByEstado(estado);
    }

    @Transactional
    public TextosModel updateEstado(Integer id, Integer estado) {
        TextosModel texto = textosRepo.findById(id).orElse(null);
        if (texto == null) {
            return null;
        }
        if (estado == 0) {
            ensureNoLoanedCopies(texto);
        }
        texto.setEstado(estado);
        return textosRepo.save(texto);
    }

    public Iterable<TextosModel> searchByTitulo(String titulo, Integer estado) {
        if (titulo == null || titulo.isBlank()) {
            return getTextos(estado);
        }
        return estado == null
                ? textosRepo.findByTituloContainingIgnoreCase(titulo)
                : textosRepo.findByTituloContainingIgnoreCaseAndEstado(titulo, estado);
    }

    @Transactional(readOnly = true)
    public List<DigitalTextResponseDTO> searchDigitalTexts(
            String titulo, String autor, String area, String editorial, String tipo) {
        return textosRepo.findByEstado(1).stream()
                .filter(texto -> contains(texto.getTitulo(), titulo))
                .filter(texto -> contains(texto.getAreas() == null ? null : texto.getAreas().getNombre(), area))
                .filter(texto -> contains(
                        texto.getEditorial() == null ? null : texto.getEditorial().getNombre(), editorial))
                .flatMap(texto -> texto.getTipoTexes() == null
                        ? java.util.stream.Stream.empty()
                        : texto.getTipoTexes().stream()
                                .filter(tipoTexto -> tipoTexto.getCodtipo() != null
                                        && Objects.equals(tipoTexto.getCodtipo().getSw(), 1)
                                        && Objects.equals(tipoTexto.getCodtipo().getEstado(), 1))
                                .filter(tipoTexto -> contains(tipoTexto.getCodtipo().getNombre(), tipo))
                                .filter(tipoTexto -> tipoTexto.getDocum() != null
                                        && !tipoTexto.getDocum().isBlank())
                                .filter(tipoTexto -> contains(
                                        texto.getAutores() == null ? null : texto.getAutores().stream()
                                                .map(author -> String.join(" ",
                                                        author.getNombre() == null ? "" : author.getNombre(),
                                                        author.getAp() == null ? "" : author.getAp(),
                                                        author.getAm() == null ? "" : author.getAm()))
                                                .reduce("", (left, right) -> left + " " + right),
                                        autor))
                                .map(tipoTexto -> toDigitalResponse(texto, tipoTexto)))
                .toList();
    }

    @Transactional
    public DigitalTextResponseDTO attachDigitalDocument(Integer codt, Integer codtipo, String fileName) {
        TextosModel texto = textosRepo.findById(codt)
                .filter(item -> Objects.equals(item.getEstado(), 1))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Texto activo no encontrado."));
        TiposModel tipo = tiposRepo.findById(codtipo)
                .filter(item -> Objects.equals(item.getEstado(), 1))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo activo no encontrado."));
        if (!Objects.equals(tipo.getSw(), 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo no admite documentos digitales.");
        }

        TipoTex tipoTexto = tipoTexRepo.findByCodt_CodtAndCodtipo_Codtipo(codt, codtipo)
                .orElseGet(TipoTex::new);
        tipoTexto.setCodt(texto);
        tipoTexto.setCodtipo(tipo);
        tipoTexto.setDocum(fileName);
        TipoTex saved = tipoTexRepo.save(tipoTexto);
        return toDigitalResponse(texto, saved);
    }

    @Transactional(readOnly = true)
    public String getDigitalDocumentName(Integer codtx) {
        TipoTex tipoTexto = tipoTexRepo.findById(codtx)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento digital no encontrado."));
        if (tipoTexto.getCodtipo() == null || !Objects.equals(tipoTexto.getCodtipo().getSw(), 1)
                || !Objects.equals(tipoTexto.getCodtipo().getEstado(), 1)
                || tipoTexto.getCodt() == null || !Objects.equals(tipoTexto.getCodt().getEstado(), 1)
                || tipoTexto.getDocum() == null || tipoTexto.getDocum().isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento digital no disponible.");
        }
        return tipoTexto.getDocum();
    }

    private DigitalTextResponseDTO toDigitalResponse(TextosModel texto, TipoTex tipoTexto) {
        List<String> autores = texto.getAutores() == null
                ? List.of()
                : texto.getAutores().stream()
                        .map(author -> String.join(" ",
                                author.getNombre() == null ? "" : author.getNombre(),
                                author.getAp() == null ? "" : author.getAp(),
                                author.getAm() == null ? "" : author.getAm()).trim())
                        .toList();
        return new DigitalTextResponseDTO(
                tipoTexto.getCodtx(),
                texto.getCodt(),
                tipoTexto.getCodtipo().getCodtipo(),
                texto.getTitulo(),
                tipoTexto.getCodtipo().getNombre(),
                texto.getAreas() == null ? null : texto.getAreas().getNombre(),
                texto.getEditorial() == null ? null : texto.getEditorial().getNombre(),
                autores,
                "/digitales/" + tipoTexto.getCodtx());
    }

    private boolean contains(String value, String filter) {
        return filter == null || filter.isBlank()
                || (value != null && value.toLowerCase(Locale.ROOT).contains(filter.trim().toLowerCase(Locale.ROOT)));
    }

    private void ensureNoLoanedCopies(TextosModel texto) {
        if (texto.getEjemplares() != null
                && texto.getEjemplares().stream().anyMatch(ejemplar -> Objects.equals(ejemplar.getEstado(), 1)
                        && !Objects.equals(ejemplar.getDisponible(), 1))) {
            throw new IllegalStateException("No se puede dar de baja un texto con ejemplares prestados");
        }
    }

}
