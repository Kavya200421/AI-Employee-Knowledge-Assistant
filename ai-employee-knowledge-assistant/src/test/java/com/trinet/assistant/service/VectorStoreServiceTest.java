package com.trinet.assistant.service;

import com.trinet.assistant.entity.DocumentChunk;
import com.trinet.assistant.repository.DocumentChunkRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VectorStoreServiceTest {

    @Mock
    private DocumentChunkRepository documentChunkRepository;

    @InjectMocks
    private VectorStoreService vectorStoreService;

    @Test
    void similaritySearch_ranksMostSimilarChunkFirst() {
        DocumentChunk chunkA = chunk("Leave policy text", "1.0,0.0,0.0");   // identical to query
        DocumentChunk chunkB = chunk("Unrelated WFH text", "0.0,1.0,0.0"); // orthogonal to query

        when(documentChunkRepository.findAll()).thenReturn(List.of(chunkB, chunkA));

        List<Float> queryEmbedding = List.of(1.0f, 0.0f, 0.0f);
        List<DocumentChunk> results = vectorStoreService.similaritySearch(queryEmbedding, 2, 0.1);

        assertThat(results).hasSize(1); // chunkB has similarity 0, below the 0.1 threshold
        assertThat(results.get(0).getChunkText()).isEqualTo("Leave policy text");
    }

    @Test
    void similaritySearch_respectsTopK() {
        DocumentChunk chunkA = chunk("A", "1.0,0.0");
        DocumentChunk chunkB = chunk("B", "0.9,0.1");
        DocumentChunk chunkC = chunk("C", "0.8,0.2");

        when(documentChunkRepository.findAll()).thenReturn(List.of(chunkA, chunkB, chunkC));

        List<DocumentChunk> results = vectorStoreService.similaritySearch(List.of(1.0f, 0.0f), 2, 0.0);

        assertThat(results).hasSize(2);
    }

    private DocumentChunk chunk(String text, String embeddingCsv) {
        DocumentChunk c = new DocumentChunk();
        c.setDocumentName("Test Doc");
        c.setPageNumber(1);
        c.setChunkText(text);
        c.setEmbedding(embeddingCsv);
        return c;
    }
}
