package com.graphql.service;

import com.graphql.dto.CreateEmployeeInput;
import com.graphql.dto.UpdateEmployeeInput;
import com.graphql.dto.AddressDto;
import com.graphql.dto.response.EmployeeResponse;
import com.graphql.dto.response.DeleteResponse;
import com.graphql.entity.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeService {

    EmployeeResponse createEmployee(CreateEmployeeInput input);
    
    List<Employee> getAllEmployees();
    
    Optional<Employee> getEmployeeById(Long id);
    
    List<Employee> getEmployeesByRole(String role);
    
    List<Employee> searchEmployeesByName(String searchTerm);
    
    EmployeeResponse updateEmployee(Long id, UpdateEmployeeInput input);
    
    DeleteResponse deleteEmployee(Long id);
    
    EmployeeResponse updateEmployeeAddress(Long employeeId, AddressDto addressDto);
}
