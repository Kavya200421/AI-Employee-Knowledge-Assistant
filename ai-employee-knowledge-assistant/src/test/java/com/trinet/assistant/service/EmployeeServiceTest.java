package com.trinet.assistant.service;

import com.trinet.assistant.dto.EmployeeDto;
import com.trinet.assistant.entity.Employee;
import com.trinet.assistant.exception.EmployeeNotFoundException;
import com.trinet.assistant.exception.InvalidRequestException;
import com.trinet.assistant.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private EmployeeDto sampleDto;

    @BeforeEach
    void setUp() {
        sampleDto = new EmployeeDto(null, "Aarav Sharma", "aarav@company.com", "Engineering", "Software Engineer");
    }

    @Test
    void createEmployee_savesAndReturnsDto() {
        when(employeeRepository.existsByEmail(sampleDto.getEmail())).thenReturn(false);
        Employee saved = new Employee(1L, sampleDto.getName(), sampleDto.getEmail(), sampleDto.getDepartment(), sampleDto.getDesignation());
        when(employeeRepository.save(any(Employee.class))).thenReturn(saved);

        EmployeeDto result = employeeService.createEmployee(sampleDto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Aarav Sharma");
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void createEmployee_duplicateEmail_throwsInvalidRequestException() {
        when(employeeRepository.existsByEmail(sampleDto.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(sampleDto))
                .isInstanceOf(InvalidRequestException.class);

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void getEmployeeById_found_returnsDto() {
        Employee employee = new Employee(1L, "Aarav Sharma", "aarav@company.com", "Engineering", "Software Engineer");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeDto result = employeeService.getEmployeeById(1L);

        assertThat(result.getEmail()).isEqualTo("aarav@company.com");
    }

    @Test
    void getEmployeeById_notFound_throwsException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getAllEmployees_returnsMappedList() {
        Employee e1 = new Employee(1L, "A", "a@company.com", "Eng", "SE");
        Employee e2 = new Employee(2L, "B", "b@company.com", "HR", "Exec");
        when(employeeRepository.findAll()).thenReturn(List.of(e1, e2));

        List<EmployeeDto> result = employeeService.getAllEmployees();

        assertThat(result).hasSize(2);
    }

    @Test
    void deleteEmployee_notFound_throwsException() {
        when(employeeRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> employeeService.deleteEmployee(5L))
                .isInstanceOf(EmployeeNotFoundException.class);
    }
}
