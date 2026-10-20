package com.proyecto.Backend.services;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.proyecto.Backend.models.Dto.MediaServiceInterface;

import jakarta.annotation.PostConstruct;

@Service
public class MediaService implements MediaServiceInterface {

    private static final Logger log = LoggerFactory.getLogger(MediaService.class);

    @Value("${media.location:uploads}")
    private String mediaLocation;

    private Path rootLocation;

    @Override
    @PostConstruct
    public void init() throws IOException {
        try {
            rootLocation = Paths.get(mediaLocation).toAbsolutePath().normalize();
            Files.createDirectories(rootLocation);
            log.info("Directorio de almacenamiento de archivos inicializado en: {}", rootLocation);
        } catch (IOException e) {
            log.error("No se pudo inicializar la carpeta de almacenamiento de medios en: {}", mediaLocation, e);
            throw new RuntimeException("No se pudo inicializar la carpeta de almacenamiento de archivos", e);
        }
    }

    @Override
    public String store(MultipartFile multipartFile) {
        try {
            if (multipartFile == null || multipartFile.isEmpty()) {
                throw new IllegalArgumentException("No se puede guardar un archivo vacio o nulo.");
            }

            String originalFilename = StringUtils.cleanPath(
                multipartFile.getOriginalFilename() != null ? multipartFile.getOriginalFilename() : "archivo"
            );
            
            String cleanFilename = Paths.get(originalFilename).getFileName().toString();
            String uniqueFilename = UUID.randomUUID().toString() + "_" + cleanFilename;

            Path destinationFile = rootLocation.resolve(uniqueFilename).normalize().toAbsolutePath();

            if (!destinationFile.startsWith(rootLocation)) {
                log.warn("Intento de Path Traversal al almacenar archivo: {}", originalFilename);
                throw new SecurityException("No se permite almacenar archivos fuera del directorio actual.");
            }

            try (InputStream inputStream = multipartFile.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }
            log.info("Archivo almacenado exitosamente: {}", uniqueFilename);
            return uniqueFilename;
        } catch (IOException e) {
            log.error("Error al almacenar el archivo: {}", multipartFile.getOriginalFilename(), e);
            throw new RuntimeException("Error al almacenar el archivo: " + e.getMessage(), e);
        }
    }

    @Override
    public Resource loadAsResource(String fileName) {
        try {
            if (fileName == null || fileName.isBlank()) {
                throw new IllegalArgumentException("El nombre del archivo no puede estar vacio.");
            }

            Path file = rootLocation.resolve(fileName).normalize().toAbsolutePath();

            if (!file.startsWith(rootLocation)) {
                log.warn("Intento de Path Traversal detectado en lectura de recurso: {}", fileName);
                throw new SecurityException("Acceso no permitido al archivo fuera del directorio autorizado.");
            }

            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                log.warn("Archivo no encontrado o no legible: {}", fileName);
                throw new RuntimeException("Archivo no encontrado o no legible: " + fileName);
            }
        } catch (MalformedURLException e) {
            log.error("URL malformada para el archivo: {}", fileName, e);
            throw new RuntimeException("Error al cargar el archivo: " + fileName, e);
        }
    }
}

