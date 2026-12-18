package com.proyecto.Backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.proyecto.Backend.models.TipoTex;
import com.proyecto.Backend.models.TiposModel;
import com.proyecto.Backend.models.Dto.DigitalTextResponseDTO;
import com.proyecto.Backend.models.Dto.TextoResponseDTO;
import com.proyecto.Backend.models.Dto.TextoTipoResponseDTO;
import com.proyecto.Backend.models.TextosModel;
import com.proyecto.Backend.exceptions.DigitalDocumentException;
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
    @Transactional(readOnly = true)
    public List<TextoResponseDTO> getTextos() {
        return toTextoResponses(textosRepo.findAll());
    }

    @Transactional
    public TextoResponseDTO saveTextos(TextosModel textos) {
        if (textos.getEstado() == null) {
            textos.setEstado(1);
        }
        return toTextoResponse(textosRepo.save(textos));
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

    @Transactional(readOnly = true)
    public TextoResponseDTO getTextoResponseById(Integer id) {
        return textosRepo.findById(id)
                .map(this::toTextoResponse)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<TextoTipoResponseDTO> getTiposTexto(Integer codt) {
        requireTexto(codt);
        return tipoTexRepo.findByCodt_Codt(codt).stream()
                .map(this::toTipoResponse)
                .sorted(Comparator.comparing(
                        TextoTipoResponseDTO::nombre,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    @Transactional
    public TextoTipoResponseDTO addTipoTexto(Integer codt, Integer codtipo) {
        TextosModel texto = requireActiveTexto(codt);
        TiposModel tipo = requireActiveTipo(codtipo);
        if (tipoTexRepo.findByCodt_CodtAndCodtipo_Codtipo(codt, codtipo).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El tipo ya esta asociado al texto.");
        }

        TipoTex relacion = new TipoTex();
        relacion.setCodt(texto);
        relacion.setCodtipo(tipo);
        return toTipoResponse(tipoTexRepo.save(relacion));
    }

    @Transactional
    public List<TextoTipoResponseDTO> replaceTiposTexto(Integer codt, List<Integer> codigosTipo) {
        TextosModel texto = requireActiveTexto(codt);
        if (codigosTipo == null || codigosTipo.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Debe enviar una lista de codigos de tipo.");
        }
        if (new HashSet<>(codigosTipo).size() != codigosTipo.size()) {
            throw new IllegalArgumentException("No se permiten tipos duplicados.");
        }

        List<TiposModel> requestedTypes = tiposRepo.findAllById(codigosTipo);
        if (requestedTypes.size() != codigosTipo.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Uno o mas tipos no existen.");
        }
        if (requestedTypes.stream().anyMatch(tipo -> !Objects.equals(tipo.getEstado(), 1))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se pueden asociar tipos activos.");
        }

        Map<Integer, TiposModel> typesById = new HashMap<>();
        requestedTypes.forEach(tipo -> typesById.put(tipo.getCodtipo(), tipo));
        List<TipoTex> currentRelations = tipoTexRepo.findByCodt_Codt(codt);
        Map<Integer, TipoTex> currentByType = new HashMap<>();
        currentRelations.stream()
                .filter(relacion -> relacion.getCodtipo() != null)
                .forEach(relacion -> currentByType.putIfAbsent(
                        relacion.getCodtipo().getCodtipo(), relacion));

        List<TipoTex> removedRelations = currentRelations.stream()
                .filter(relacion -> relacion.getCodtipo() == null
                        || !typesById.containsKey(relacion.getCodtipo().getCodtipo()))
                .toList();
        if (removedRelations.stream().anyMatch(relacion ->
                relacion.getDocum() != null && !relacion.getDocum().isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede quitar un tipo mientras tenga un documento digital asociado.");
        }
        if (!removedRelations.isEmpty()) {
            tipoTexRepo.deleteAll(removedRelations);
        }

        List<TipoTex> resultingRelations = new ArrayList<>();
        List<TipoTex> newRelations = new ArrayList<>();
        for (Integer codtipo : codigosTipo) {
            TipoTex existing = currentByType.get(codtipo);
            if (existing != null) {
                resultingRelations.add(existing);
                continue;
            }
            TipoTex relacion = new TipoTex();
            relacion.setCodt(texto);
            relacion.setCodtipo(typesById.get(codtipo));
            newRelations.add(relacion);
        }
        resultingRelations.addAll(tipoTexRepo.saveAll(newRelations));
        return resultingRelations.stream()
                .map(this::toTipoResponse)
                .sorted(Comparator.comparing(
                        TextoTipoResponseDTO::nombre,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    @Transactional
    public TextoResponseDTO updateTextos(Integer id, TextosModel cambios) {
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
        return toTextoResponse(textosRepo.save(actual));
    }

    @Transactional(readOnly = true)
    public List<TextoResponseDTO> getTextos(Integer estado) {
        List<TextosModel> textos = estado == null
                ? textosRepo.findAll()
                : textosRepo.findByEstado(estado);
        return toTextoResponses(textos);
    }

    @Transactional
    public TextoResponseDTO updateEstado(Integer id, Integer estado) {
        TextosModel texto = textosRepo.findById(id).orElse(null);
        if (texto == null) {
            return null;
        }
        if (estado == 0) {
            ensureNoLoanedCopies(texto);
        }
        texto.setEstado(estado);
        return toTextoResponse(textosRepo.save(texto));
    }

    @Transactional(readOnly = true)
    public List<TextoResponseDTO> searchByTitulo(String titulo, Integer estado) {
        if (titulo == null || titulo.isBlank()) {
            return getTextos(estado);
        }
        List<TextosModel> textos = estado == null
                ? textosRepo.findByTituloContainingIgnoreCase(titulo)
                : textosRepo.findByTituloContainingIgnoreCaseAndEstado(titulo, estado);
        return toTextoResponses(textos);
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
                .orElseThrow(() -> new DigitalDocumentException(HttpStatus.NOT_FOUND, "Texto activo no encontrado."));
        TiposModel tipo = tiposRepo.findById(codtipo)
                .filter(item -> Objects.equals(item.getEstado(), 1))
                .orElseThrow(() -> new DigitalDocumentException(HttpStatus.NOT_FOUND, "Tipo activo no encontrado."));
        if (!Objects.equals(tipo.getSw(), 1)) {
            throw new DigitalDocumentException(HttpStatus.BAD_REQUEST, "El tipo no admite documentos digitales.");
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
                .orElseThrow(() -> new DigitalDocumentException(HttpStatus.NOT_FOUND, "Documento digital no encontrado."));
        if (tipoTexto.getCodtipo() == null || !Objects.equals(tipoTexto.getCodtipo().getSw(), 1)
                || !Objects.equals(tipoTexto.getCodtipo().getEstado(), 1)
                || tipoTexto.getCodt() == null || !Objects.equals(tipoTexto.getCodt().getEstado(), 1)
                || tipoTexto.getDocum() == null || tipoTexto.getDocum().isBlank()) {
            throw new DigitalDocumentException(HttpStatus.NOT_FOUND, "Documento digital no disponible.");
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

    private TextoTipoResponseDTO toTipoResponse(TipoTex relacion) {
        TiposModel tipo = relacion.getCodtipo();
        return new TextoTipoResponseDTO(
                relacion.getCodtx(),
                tipo == null ? null : tipo.getCodtipo(),
                tipo == null ? null : tipo.getNombre(),
                tipo == null ? null : tipo.getEstado(),
                tipo == null ? null : tipo.getSw(),
                relacion.getDocum() != null && !relacion.getDocum().isBlank());
    }

    private TextoResponseDTO toTextoResponse(TextosModel texto) {
        return toTextoResponses(List.of(texto)).get(0);
    }

    private List<TextoResponseDTO> toTextoResponses(List<TextosModel> textos) {
        if (textos.isEmpty()) {
            return List.of();
        }

        List<Integer> codigosTexto = textos.stream()
                .map(TextosModel::getCodt)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Integer, List<TextoTipoResponseDTO>> tiposPorTexto = tipoTexRepo
                .findByCodt_CodtIn(codigosTexto).stream()
                .filter(relacion -> relacion.getCodt() != null && relacion.getCodt().getCodt() != null)
                .collect(java.util.stream.Collectors.groupingBy(
                        relacion -> relacion.getCodt().getCodt(),
                        java.util.stream.Collectors.mapping(
                                this::toTipoResponse,
                                java.util.stream.Collectors.toList())));

        return textos.stream()
                .map(texto -> new TextoResponseDTO(
                        texto.getCodt(),
                        texto.getTitulo(),
                        texto.getResumen(),
                        texto.getIsbn(),
                        texto.getEdicion(),
                        texto.getFechapub(),
                        texto.getEstado(),
                        texto.getAutores() == null ? List.of() : texto.getAutores(),
                        texto.getAreas(),
                        texto.getEditorial(),
                        tiposPorTexto.getOrDefault(texto.getCodt(), List.of()).stream()
                                .sorted(Comparator.comparing(
                                        TextoTipoResponseDTO::nombre,
                                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                                .toList()))
                .toList();
    }

    private TextosModel requireTexto(Integer codt) {
        return textosRepo.findById(codt)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Texto no encontrado."));
    }

    private TextosModel requireActiveTexto(Integer codt) {
        return textosRepo.findById(codt)
                .filter(texto -> Objects.equals(texto.getEstado(), 1))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Texto activo no encontrado."));
    }

    private TiposModel requireActiveTipo(Integer codtipo) {
        return tiposRepo.findById(codtipo)
                .filter(tipo -> Objects.equals(tipo.getEstado(), 1))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo activo no encontrado."));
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
