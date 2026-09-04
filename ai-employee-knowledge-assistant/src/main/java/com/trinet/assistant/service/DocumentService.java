package com.trinet.assistant.service;

import com.trinet.assistant.exception.DocumentProcessingException;
import com.trinet.assistant.exception.InvalidRequestException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the "document ingestion" half of the RAG pipeline:
 * PDF -> extract text per page -> split into chunks -> embed -> store.
 */
@Service
public class DocumentService {

    private static final int CHUNK_SIZE = 800;     // characters per chunk
    private static final int CHUNK_OVERLAP = 150;  // overlap so we don't cut sentences in half at boundaries

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;

    public DocumentService(EmbeddingService embeddingService, VectorStoreService vectorStoreService) {
        this.embeddingService = embeddingService;
        this.vectorStoreService = vectorStoreService;
    }

    public int uploadAndProcess(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidRequestException("No file was uploaded");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            throw new InvalidRequestException("Only PDF files are supported");
        }

        int chunksStored = 0;

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            int totalPages = document.getNumberOfPages();

            for (int page = 1; page <= totalPages; page++) {
                stripper.setStartPage(page);
                stripper.setEndPage(page);
                String pageText = stripper.getText(document);

                if (pageText == null || pageText.isBlank()) {
                    continue;
                }

                List<String> chunks = splitIntoChunks(pageText);
                for (String chunk : chunks) {
                    List<Float> embedding = embeddingService.embed(chunk);
                    vectorStoreService.save(filename, page, chunk, embedding);
                    chunksStored++;
                }
            }
        } catch (IOException ex) {
            throw new DocumentProcessingException("Could not read or parse the uploaded PDF: " + ex.getMessage(), ex);
        }

        if (chunksStored == 0) {
            throw new DocumentProcessingException("No extractable text was found in this PDF (it may be a scanned image without OCR)");
        }

        return chunksStored;
    }

    private List<String> splitIntoChunks(String text) {
        List<String> chunks = new ArrayList<>();
        String cleaned = text.replaceAll("\\s+", " ").trim();

        if (cleaned.isEmpty()) {
            return chunks;
        }

        int start = 0;
        while (start < cleaned.length()) {
            int end = Math.min(start + CHUNK_SIZE, cleaned.length());
            chunks.add(cleaned.substring(start, end));
            if (end == cleaned.length()) {
                break;
            }
            start = end - CHUNK_OVERLAP;
        }
        return chunks;
    }
}
