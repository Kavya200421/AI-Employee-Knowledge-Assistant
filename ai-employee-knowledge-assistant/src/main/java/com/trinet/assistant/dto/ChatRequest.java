package com.trinet.assistant.dto;

import jakarta.validation.constraints.NotBlank;

public class ChatRequest {

    @NotBlank(message = "Question must not be empty")
    private String question;

    // Optional: lets the frontend tell the agent which employee is asking,
    // so tools like getLeaveBalance() know whose record to fetch.
    private Long employeeId;

    public ChatRequest() {
    }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
}
