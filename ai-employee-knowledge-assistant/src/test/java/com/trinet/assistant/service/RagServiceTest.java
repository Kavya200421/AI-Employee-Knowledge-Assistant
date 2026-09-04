package com.trinet.assistant.service;

import com.trinet.assistant.dto.ChatResponse;
import com.trinet.assistant.exception.InvalidRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RagServiceTest {

    @Mock
    private EmbeddingService embeddingService;

    @Mock
    private VectorStoreService vectorStoreService;

    @Mock
    private LlmService llmService;

    @InjectMocks
    private RagService ragService;

    @Test
    void answer_blankQuestion_throwsInvalidRequestException() {
        assertThatThrownBy(() -> ragService.answer("   "))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void answer_noDocumentsUploaded_returnsHelpfulMessageWithoutCallingLlm() {
        when(vectorStoreService.isEmpty()).thenReturn(true);

        ChatResponse response = ragService.answer("How many casual leaves do I get?");

        assertThat(response.getAnswer()).contains("No documents have been uploaded");
        assertThat(response.getSources()).isEmpty();
    }
}
