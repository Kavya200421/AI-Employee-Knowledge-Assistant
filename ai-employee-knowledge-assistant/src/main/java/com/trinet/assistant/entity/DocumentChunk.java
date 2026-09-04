package com.trinet.assistant.entity;

import jakarta.persistence.*;

/**
 * Represents one chunk of text extracted from an uploaded HR policy PDF,
 * together with its embedding vector (stored as a comma-separated string
 * of floats). This table acts as our simple "vector database" - for a
 * fresher project we avoid standing up a separate vector DB service and
 * instead store embeddings in MySQL, then compute cosine similarity in
 * Java at query time. This keeps the architecture easy to explain while
 * still demonstrating the full RAG pipeline.
 */
@Entity
@Table(name = "document_chunks")
public class DocumentChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_name", nullable = false)
    private String documentName;

    @Column(name = "page_number")
    private Integer pageNumber;

    @Lob
    @Column(name = "chunk_text", nullable = false, columnDefinition = "LONGTEXT")
    private String chunkText;

    @Lob
    @Column(name = "embedding", nullable = false, columnDefinition = "LONGTEXT")
    private String embedding; // comma-separated floats

    public DocumentChunk() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDocumentName() { return documentName; }
    public void setDocumentName(String documentName) { this.documentName = documentName; }

    public Integer getPageNumber() { return pageNumber; }
    public void setPageNumber(Integer pageNumber) { this.pageNumber = pageNumber; }

    public String getChunkText() { return chunkText; }
    public void setChunkText(String chunkText) { this.chunkText = chunkText; }

    public String getEmbedding() { return embedding; }
    public void setEmbedding(String embedding) { this.embedding = embedding; }
}
