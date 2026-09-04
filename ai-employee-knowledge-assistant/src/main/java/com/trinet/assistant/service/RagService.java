package com.trinet.assistant.service;

import com.trinet.assistant.dto.ChatResponse;
import com.trinet.assistant.dto.SourceDto;
import com.trinet.assistant.entity.DocumentChunk;
import com.trinet.assistant.exception.InvalidRequestException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * The core RAG (Retrieval-Augmented Generation) pipeline:
 *
 *   question -> embed question -> similarity search over stored chunks
 *   -> build a prompt containing only the retrieved chunks as context
 *   -> ask the LLM to answer strictly from that context
 *   -> return the answer plus which document/page it came from
 */
@Service
public class RagService {

    private static final int TOP_K = 4;
    private static final double MIN_SCORE = 0.15;

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;
    private final LlmService llmService;

    public RagService(EmbeddingService embeddingService, VectorStoreService vectorStoreService, LlmService llmService) {
        this.embeddingService = embeddingService;
        this.vectorStoreService = vectorStoreService;
        this.llmService = llmService;
    }

    public ChatResponse answer(String question) {
        if (question == null || question.isBlank()) {
            throw new InvalidRequestException("Question must not be empty");
        }

        if (vectorStoreService.isEmpty()) {
            return new ChatResponse(
                    "No documents have been uploaded yet, so I have no policy information to search. Please upload an HR policy PDF first.",
                    List.of(), "searchCompanyPolicy");
        }

        List<Float> questionEmbedding = embeddingService.embed(question);
        List<DocumentChunk> relevantChunks = vectorStoreService.similaritySearch(questionEmbedding, TOP_K, MIN_SCORE);

        if (relevantChunks.isEmpty()) {
            return new ChatResponse(
                    "I couldn't find information about that in the uploaded documents.",
                    List.of(), "searchCompanyPolicy");
        }

        String context = relevantChunks.stream()
                .map(c -> "[" + c.getDocumentName() + ", Page " + c.getPageNumber() + "]\n" + c.getChunkText())
                .collect(Collectors.joining("\n\n---\n\n"));

        String systemPrompt = """
                You are an HR policy assistant for a company. Answer the user's question using ONLY the
                context provided below, which was retrieved from the company's HR policy documents.
                If the answer is not contained in the context, say clearly that the information was not
                found in the uploaded documents. Do not make up information that is not in the context.
                Keep answers concise and professional.

                Context:
                %s
                """.formatted(context);

        String answer = llmService.chat(systemPrompt, question);

        List<SourceDto> sources = relevantChunks.stream()
                .map(c -> new SourceDto(c.getDocumentName(), c.getPageNumber()))
                .distinct()
                .collect(Collectors.toList());

        return new ChatResponse(answer, sources, "searchCompanyPolicy");
    }
}
