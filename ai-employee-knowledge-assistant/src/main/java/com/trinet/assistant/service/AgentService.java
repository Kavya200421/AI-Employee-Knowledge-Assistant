package com.trinet.assistant.service;

import com.trinet.assistant.dto.ChatResponse;
import com.trinet.assistant.dto.EmployeeDto;
import com.trinet.assistant.entity.LeaveBalance;
import com.trinet.assistant.exception.InvalidRequestException;
import com.trinet.assistant.repository.LeaveBalanceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * A small, easy-to-explain AI agent.
 *
 * Step 1 (route): ask the LLM which ONE tool best answers the question.
 * Step 2 (act):   call that tool in plain Java (no magic - just a method call).
 * Step 3 (respond): feed the tool's result back to the LLM to phrase a
 *                    natural-language final answer.
 *
 * Tools available:
 *   - getEmployeeDetails(employeeId)
 *   - getLeaveBalance(employeeId)
 *   - searchCompanyPolicy(question)  -> delegates to the RAG pipeline
 */
@Service
public class AgentService {

    private final LlmService llmService;
    private final EmployeeService employeeService;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final RagService ragService;

    public AgentService(LlmService llmService, EmployeeService employeeService,
                         LeaveBalanceRepository leaveBalanceRepository, RagService ragService) {
        this.llmService = llmService;
        this.employeeService = employeeService;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.ragService = ragService;
    }

    public ChatResponse handle(String question, Long employeeId) {
        if (question == null || question.isBlank()) {
            throw new InvalidRequestException("Question must not be empty");
        }

        String tool = routeToTool(question);

        return switch (tool) {
            case "getEmployeeDetails" -> callGetEmployeeDetails(question, employeeId);
            case "getLeaveBalance" -> callGetLeaveBalance(question, employeeId);
            default -> ragService.answer(question); // searchCompanyPolicy / fallback
        };
    }

    private String routeToTool(String question) {
        String systemPrompt = """
                You are a router for an internal HR assistant agent. Given the user's question,
                respond with EXACTLY ONE of the following tool names and nothing else:

                - getEmployeeDetails   (use when the user asks about their own profile/details, e.g. name, department, designation)
                - getLeaveBalance      (use when the user asks how many leaves they have left / their leave balance)
                - searchCompanyPolicy  (use for any question about HR policy, leave rules, WFH rules, benefits, attendance rules, or anything not covered by the other tools)

                Respond with only the tool name, no explanation.
                """;
        try {
            String result = llmService.chat(systemPrompt, question).trim();
            if (result.contains("getEmployeeDetails")) return "getEmployeeDetails";
            if (result.contains("getLeaveBalance")) return "getLeaveBalance";
            return "searchCompanyPolicy";
        } catch (RuntimeException ex) {
            // If routing fails for any reason, fall back to the RAG/policy search tool.
            return "searchCompanyPolicy";
        }
    }

    private ChatResponse callGetEmployeeDetails(String question, Long employeeId) {
        if (employeeId == null) {
            return new ChatResponse(
                    "I need to know which employee you are to look up your details. Please provide an employee ID.",
                    List.of(), "getEmployeeDetails");
        }
        EmployeeDto employee = employeeService.getEmployeeById(employeeId);

        String toolResult = "Employee ID: %d, Name: %s, Email: %s, Department: %s, Designation: %s"
                .formatted(employee.getId(), employee.getName(), employee.getEmail(),
                        employee.getDepartment(), employee.getDesignation());

        String finalAnswer = llmService.chat(
                "You are an HR assistant. Use the tool result below to answer the user's question naturally and concisely.\n\nTool result:\n" + toolResult,
                question);

        return new ChatResponse(finalAnswer, List.of(), "getEmployeeDetails");
    }

    private ChatResponse callGetLeaveBalance(String question, Long employeeId) {
        if (employeeId == null) {
            return new ChatResponse(
                    "I need to know which employee you are to check your leave balance. Please provide an employee ID.",
                    List.of(), "getLeaveBalance");
        }
        LeaveBalance balance = leaveBalanceRepository.findByEmployeeId(employeeId)
                .orElse(null);

        if (balance == null) {
            return new ChatResponse(
                    "No leave balance record was found for employee ID " + employeeId + ".",
                    List.of(), "getLeaveBalance");
        }

        String toolResult = "Casual leaves: %d, Sick leaves: %d, Earned leaves: %d"
                .formatted(balance.getCasualLeaves(), balance.getSickLeaves(), balance.getEarnedLeaves());

        String finalAnswer = llmService.chat(
                "You are an HR assistant. Use the tool result below to answer the user's question naturally and concisely.\n\nTool result:\n" + toolResult,
                question);

        return new ChatResponse(finalAnswer, List.of(), "getLeaveBalance");
    }
}
