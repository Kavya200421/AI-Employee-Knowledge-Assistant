package com.trinet.assistant.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trinet.assistant.dto.EmployeeDto;
import com.trinet.assistant.exception.EmployeeNotFoundException;
import com.trinet.assistant.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @Test
    void getById_notFound_returns404() throws Exception {
        when(employeeService.getEmployeeById(eq(42L))).thenThrow(new EmployeeNotFoundException(42L));

        mockMvc.perform(get("/api/employees/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with id: 42"));
    }

    @Test
    void create_validEmployee_returns201() throws Exception {
        EmployeeDto request = new EmployeeDto(null, "Aarav Sharma", "aarav@company.com", "Engineering", "Software Engineer");
        EmployeeDto saved = new EmployeeDto(1L, "Aarav Sharma", "aarav@company.com", "Engineering", "Software Engineer");
        when(employeeService.createEmployee(any(EmployeeDto.class))).thenReturn(saved);

        mockMvc.perform(post("/api/employees")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_invalidEmployee_returns400() throws Exception {
        EmployeeDto invalid = new EmployeeDto(null, "", "not-an-email", "", "");

        mockMvc.perform(post("/api/employees")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }
}
