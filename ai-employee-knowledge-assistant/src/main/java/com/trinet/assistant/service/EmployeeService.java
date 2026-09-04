package com.trinet.assistant.service;

import com.trinet.assistant.dto.EmployeeDto;
import com.trinet.assistant.entity.Employee;
import com.trinet.assistant.exception.EmployeeNotFoundException;
import com.trinet.assistant.exception.InvalidRequestException;
import com.trinet.assistant.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public EmployeeDto createEmployee(EmployeeDto dto) {
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new InvalidRequestException("An employee with email " + dto.getEmail() + " already exists");
        }
        Employee employee = new Employee(null, dto.getName(), dto.getEmail(), dto.getDepartment(), dto.getDesignation());
        Employee saved = employeeRepository.save(employee);
        return toDto(saved);
    }

    public List<EmployeeDto> getAllEmployees() {
        return employeeRepository.findAll().stream().map(this::toDto).toList();
    }

    public EmployeeDto getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        return toDto(employee);
    }

    public EmployeeDto updateEmployee(Long id, EmployeeDto dto) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setDepartment(dto.getDepartment());
        employee.setDesignation(dto.getDesignation());
        Employee saved = employeeRepository.save(employee);
        return toDto(saved);
    }

    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        employeeRepository.deleteById(id);
    }

    private EmployeeDto toDto(Employee employee) {
        return new EmployeeDto(employee.getId(), employee.getName(), employee.getEmail(),
                employee.getDepartment(), employee.getDesignation());
    }
}
