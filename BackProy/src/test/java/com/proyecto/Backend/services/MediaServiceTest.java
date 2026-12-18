package com.proyecto.Backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

class MediaServiceTest {

    @TempDir
    Path tempDir;

    private MediaService mediaService;

    @BeforeEach
    void setUp() throws Exception {
        mediaService = new MediaService();
        ReflectionTestUtils.setField(mediaService, "mediaLocation", tempDir.toString());
        ReflectionTestUtils.setField(mediaService, "maxFileSize", 1024L);
        mediaService.init();
    }

    @Test
    void storesImageUsingGeneratedNameAndRecognizedExtension() {
        byte[] pngHeader = {
            (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0
        };
        MockMultipartFile file = new MockMultipartFile("foto", "profile.png", "image/png", pngHeader);

        String fileName = mediaService.store(file);

        assertTrue(fileName.endsWith(".png"));
        assertFalse(fileName.contains("profile"));
        assertTrue(Files.exists(tempDir.resolve(fileName)));
        assertEquals("image/png", mediaService.getMediaType(fileName).toString());
    }

    @Test
    void rejectsNonImageContent() {
        MockMultipartFile file = new MockMultipartFile("foto", "profile.jpg", "image/jpeg", "not an image".getBytes());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> mediaService.store(file));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void rejectsFilesLargerThanConfiguredLimit() {
        byte[] oversized = new byte[1025];
        oversized[0] = (byte) 0xFF;
        oversized[1] = (byte) 0xD8;
        oversized[2] = (byte) 0xFF;
        MockMultipartFile file = new MockMultipartFile("foto", "profile.jpg", "image/jpeg", oversized);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> mediaService.store(file));

        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, exception.getStatusCode());
    }

    @Test
    void rejectsPathsOutsideUploadsDirectory() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> mediaService.loadAsResource("../outside.png"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }
}
