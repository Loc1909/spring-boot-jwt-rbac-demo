package com.example.demo.mapper;

import com.example.demo.dto.EmployeeDTO;
import com.example.demo.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {
    public EmployeeDTO toDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(employee.getId());
        dto.setFirstname(employee.getFirstname());
        dto.setLastname(employee.getLastname());
        dto.setBirthdate(employee.getBirthdate());
        dto.setSupervisor(employee.getSupervisor());
        return dto;
    }

    public Employee toEntity(EmployeeDTO dto) {
        Employee employee = new Employee();
        if (dto.getId() != null) {
            employee.setId(dto.getId());
        }
        employee.setFirstname(dto.getFirstname());
        employee.setLastname(dto.getLastname());
        employee.setBirthdate(dto.getBirthdate());
        if (dto.getSupervisor() != null) {
            employee.setSupervisor(dto.getSupervisor());
        }
        return employee;
    }
}
