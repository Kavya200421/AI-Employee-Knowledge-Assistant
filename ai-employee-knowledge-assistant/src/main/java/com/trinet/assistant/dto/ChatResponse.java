package com.trinet.assistant.dto;

import java.util.List;

public class ChatResponse {

    private String answer;
    private List<SourceDto> sources;
    private String toolUsed; // which agent tool (if any) was invoked, for transparency/debugging

    public ChatResponse() {
    }

    public ChatResponse(String answer, List<SourceDto> sources, String toolUsed) {
        this.answer = answer;
        this.sources = sources;
        this.toolUsed = toolUsed;
    }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public List<SourceDto> getSources() { return sources; }
    public void setSources(List<SourceDto> sources) { this.sources = sources; }

    public String getToolUsed() { return toolUsed; }
    public void setToolUsed(String toolUsed) { this.toolUsed = toolUsed; }
}
