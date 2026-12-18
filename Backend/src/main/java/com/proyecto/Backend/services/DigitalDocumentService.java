package com.proyecto.Backend.services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.proyecto.Backend.exceptions.DigitalDocumentException;

import jakarta.annotation.PostConstruct;

@Service
public class DigitalDocumentService {

    @Value("${digital.location:${media.location:uploads}/digitales}")
    private String location;

    @Value("${digital.max-file-size:52428800}")
    private long maxFileSize;

    private Path root;

    @PostConstruct
    public void init() throws IOException {
        root = Paths.get(location).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new DigitalDocumentException(HttpStatus.BAD_REQUEST, "Debe adjuntar un documento PDF.");
        }
        if (file.getSize() > maxFileSize) {
            throw new DigitalDocumentException(HttpStatus.PAYLOAD_TOO_LARGE, "El documento supera el limite permitido.");
        }

        try (InputStream input = file.getInputStream()) {
            byte[] signature = input.readNBytes(5);
            if (signature.length != 5
                    || signature[0] != '%' || signature[1] != 'P' || signature[2] != 'D'
                    || signature[3] != 'F' || signature[4] != '-') {
                throw new DigitalDocumentException(HttpStatus.BAD_REQUEST, "El documento debe ser un PDF valido.");
            }
        } catch (IOException exception) {
            throw new DigitalDocumentException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo leer el documento.", exception);
        }

        String fileName = UUID.randomUUID() + ".pdf";
        try (InputStream input = file.getInputStream()) {
            Files.copy(input, resolve(fileName));
            return fileName;
        } catch (IOException exception) {
            throw new DigitalDocumentException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar el documento.", exception);
        }
    }

    public Resource load(String fileName) {
        Path file = resolve(fileName);
        try {
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new DigitalDocumentException(HttpStatus.NOT_FOUND, "Documento digital no encontrado.");
            }
            return resource;
        } catch (IOException exception) {
            throw new DigitalDocumentException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo cargar el documento.", exception);
        }
    }

    public void delete(String fileName) {
        try {
            Files.deleteIfExists(resolve(fileName));
        } catch (IOException exception) {
            throw new DigitalDocumentException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo limpiar el documento.", exception);
        }
    }

    private Path resolve(String fileName) {
        if (fileName == null || !fileName.matches("[0-9a-fA-F-]{36}\\.pdf")) {
            throw new DigitalDocumentException(HttpStatus.BAD_REQUEST, "Identificador de documento invalido.");
        }
        Path file = root.resolve(fileName).normalize().toAbsolutePath();
        if (!file.startsWith(root) || file.equals(root)) {
            throw new DigitalDocumentException(HttpStatus.BAD_REQUEST, "Identificador de documento invalido.");
        }
        return file;
    }
}
