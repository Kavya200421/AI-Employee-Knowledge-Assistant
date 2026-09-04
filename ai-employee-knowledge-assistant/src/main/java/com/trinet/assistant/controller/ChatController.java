package com.trinet.assistant.controller;

import com.trinet.assistant.dto.ChatRequest;
import com.trinet.assistant.dto.ChatResponse;
import com.trinet.assistant.service.AgentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final AgentService agentService;

    public ChatController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        ChatResponse response = agentService.handle(request.getQuestion(), request.getEmployeeId());
        return ResponseEntity.ok(response);
    }
}
