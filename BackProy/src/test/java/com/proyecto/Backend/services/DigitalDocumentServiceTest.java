package com.proyecto.Backend.services;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

class DigitalDocumentServiceTest {

    @TempDir
    Path tempDir;

    private DigitalDocumentService service;

    @BeforeEach
    void setUp() throws Exception {
        service = new DigitalDocumentService();
        ReflectionTestUtils.setField(service, "location", tempDir.toString());
        ReflectionTestUtils.setField(service, "maxFileSize", 1024L);
        service.init();
    }

    @Test
    void storesValidPdfUnderGeneratedName() throws Exception {
        MockMultipartFile pdf = new MockMultipartFile(
                "archivo", "book.pdf", "application/pdf",
                "%PDF-1.7\ncontent".getBytes(StandardCharsets.UTF_8));

        String fileName = service.store(pdf);

        assertTrue(fileName.matches("[0-9a-fA-F-]{36}\\.pdf"));
        assertTrue(Files.exists(tempDir.resolve(fileName)));
        assertTrue(service.load(fileName).exists());
    }

    @Test
    void rejectsNonPdfContentEvenWhenFileNameLooksLikePdf() {
        MockMultipartFile notPdf = new MockMultipartFile(
                "archivo", "book.pdf", "application/pdf",
                "not a pdf".getBytes(StandardCharsets.UTF_8));

        assertThrows(ResponseStatusException.class, () -> service.store(notPdf));
    }
}
