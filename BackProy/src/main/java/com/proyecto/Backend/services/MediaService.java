package com.proyecto.Backend.services;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.Backend.models.Dto.MediaServiceInterface;

import jakarta.annotation.PostConstruct;

@Service
public class MediaService implements MediaServiceInterface {

    private static final Logger log = LoggerFactory.getLogger(MediaService.class);

    @Value("${media.location:uploads}")
    private String mediaLocation;

    @Value("${media.max-file-size:5242880}")
    private long maxFileSize;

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
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe enviar una imagen.");
            }

            if (multipartFile.getSize() > maxFileSize) {
                throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "La imagen supera el límite permitido de 5 MB.");
            }

            String extension = detectImageExtension(multipartFile);
            String uniqueFilename = UUID.randomUUID() + extension;
            Path destinationFile = resolveSafePath(uniqueFilename);

            try (InputStream inputStream = multipartFile.getInputStream()) {
                Files.copy(inputStream, destinationFile);
            }
            log.info("Archivo almacenado exitosamente: {}", uniqueFilename);
            return uniqueFilename;
        } catch (IOException e) {
            log.error("Error al almacenar la imagen", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la imagen.", e);
        }
    }

    @Override
    public Resource loadAsResource(String fileName) {
        try {
            if (fileName == null || fileName.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre del archivo no puede estar vacío.");
            }

            Path file = resolveSafePath(fileName);

            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                log.warn("Archivo no encontrado o no legible: {}", fileName);
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada.");
            }
        } catch (MalformedURLException e) {
            log.error("URL malformada para el archivo: {}", fileName, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo cargar la imagen.", e);
        }
    }

    @Override
    public void delete(String fileName) {
        try {
            Files.deleteIfExists(resolveSafePath(fileName));
        } catch (IOException e) {
            log.error("No se pudo eliminar la imagen: {}", fileName, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo limpiar la imagen cargada.", e);
        }
    }

    @Override
    public MediaType getMediaType(String fileName) {
        if (fileName == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre de imagen inválido.");
        }
        return switch (fileName.toLowerCase().substring(fileName.lastIndexOf('.') + 1)) {
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "gif" -> MediaType.IMAGE_GIF;
            case "webp" -> MediaType.parseMediaType("image/webp");
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Formato de imagen no permitido.");
        };
    }

    private String detectImageExtension(MultipartFile file) throws IOException {
        byte[] header = new byte[12];
        int bytesRead;
        try (InputStream inputStream = file.getInputStream()) {
            bytesRead = inputStream.read(header);
        }

        if (bytesRead >= 8
                && header[0] == (byte) 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G'
                && header[4] == 0x0D && header[5] == 0x0A && header[6] == 0x1A && header[7] == 0x0A) {
            return ".png";
        }
        if (bytesRead >= 3 && header[0] == (byte) 0xFF && header[1] == (byte) 0xD8 && header[2] == (byte) 0xFF) {
            return ".jpg";
        }
        if (bytesRead >= 6
                && header[0] == 'G' && header[1] == 'I' && header[2] == 'F'
                && header[3] == '8' && (header[4] == '7' || header[4] == '9') && header[5] == 'a') {
            return ".gif";
        }
        if (bytesRead >= 12
                && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
            return ".webp";
        }
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Formato de imagen no válido. Use JPG, PNG, GIF o WebP.");
    }

    private Path resolveSafePath(String fileName) {
        Path file = rootLocation.resolve(fileName).normalize().toAbsolutePath();
        if (!file.startsWith(rootLocation) || file.equals(rootLocation)) {
            log.warn("Acceso fuera del directorio de medios rechazado: {}", fileName);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre de archivo inválido.");
        }
        return file;
    }
}
