package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.proyecto.Backend.models.Dto.DigitalTextResponseDTO;
import com.proyecto.Backend.services.DigitalDocumentService;
import com.proyecto.Backend.services.TextosService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/digitales")
@RequiredArgsConstructor
public class DigitalController {

    private final TextosService textosService;
    private final DigitalDocumentService documentService;

    @GetMapping("/buscar")
    public List<DigitalTextResponseDTO> search(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String editorial,
            @RequestParam(required = false) String tipo) {
        return textosService.searchDigitalTexts(titulo, autor, area, editorial, tipo);
    }

    @PostMapping("/textos/{codt}")
    public ResponseEntity<DigitalTextResponseDTO> upload(
            @PathVariable Integer codt,
            @RequestParam Integer codtipo,
            @RequestParam("archivo") MultipartFile archivo) {
        String fileName = documentService.store(archivo);
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(textosService.attachDigitalDocument(codt, codtipo, fileName));
        } catch (RuntimeException exception) {
            try {
                documentService.delete(fileName);
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    @GetMapping("/{codtx}")
    public ResponseEntity<Resource> view(@PathVariable Integer codtx) {
        String fileName = textosService.getDigitalDocumentName(codtx);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(fileName).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.APPLICATION_PDF)
                .body(documentService.load(fileName));
    }
}
