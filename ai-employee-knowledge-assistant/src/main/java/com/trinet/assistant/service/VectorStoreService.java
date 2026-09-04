package com.trinet.assistant.service;

import com.trinet.assistant.entity.DocumentChunk;
import com.trinet.assistant.repository.DocumentChunkRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Our simplified "vector database". Real projects would use something
 * like pgvector, Pinecone, or Weaviate, but for a fresher project we
 * store embeddings as text in MySQL (see DocumentChunk) and compute
 * cosine similarity in plain Java. This is easy to explain in an
 * interview and works fine at small scale.
 */
@Service
public class VectorStoreService {

    private final DocumentChunkRepository documentChunkRepository;

    public VectorStoreService(DocumentChunkRepository documentChunkRepository) {
        this.documentChunkRepository = documentChunkRepository;
    }

    public void save(String documentName, Integer pageNumber, String chunkText, List<Float> embedding) {
        DocumentChunk chunk = new DocumentChunk();
        chunk.setDocumentName(documentName);
        chunk.setPageNumber(pageNumber);
        chunk.setChunkText(chunkText);
        chunk.setEmbedding(toCsv(embedding));
        documentChunkRepository.save(chunk);
    }

    /**
     * Returns the top-K most similar chunks to the given query embedding,
     * ranked by cosine similarity, filtering out anything below minScore
     * so unrelated documents don't get treated as relevant context.
     */
    public List<DocumentChunk> similaritySearch(List<Float> queryEmbedding, int topK, double minScore) {
        List<DocumentChunk> all = documentChunkRepository.findAll();

        return all.stream()
                .map(chunk -> new ScoredChunk(chunk, cosineSimilarity(queryEmbedding, fromCsv(chunk.getEmbedding()))))
                .filter(sc -> sc.score >= minScore)
                .sorted(Comparator.comparingDouble((ScoredChunk sc) -> sc.score).reversed())
                .limit(topK)
                .map(sc -> sc.chunk)
                .collect(Collectors.toList());
    }

    public boolean isEmpty() {
        return documentChunkRepository.count() == 0;
    }

    private double cosineSimilarity(List<Float> a, List<Float> b) {
        int len = Math.min(a.size(), b.size());
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < len; i++) {
            dot += a.get(i) * b.get(i);
            normA += a.get(i) * a.get(i);
            normB += b.get(i) * b.get(i);
        }
        if (normA == 0 || normB == 0) return 0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private String toCsv(List<Float> vector) {
        return vector.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private List<Float> fromCsv(String csv) {
        return Arrays.stream(csv.split(","))
                .map(Float::parseFloat)
                .collect(Collectors.toList());
    }

    private static class ScoredChunk {
        final DocumentChunk chunk;
        final double score;

        ScoredChunk(DocumentChunk chunk, double score) {
            this.chunk = chunk;
            this.score = score;
        }
    }
}
