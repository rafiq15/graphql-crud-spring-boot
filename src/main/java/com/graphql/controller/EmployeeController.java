package com.graphql.controller;

import com.graphql.dto.CreateEmployeeInput;
import com.graphql.dto.UpdateEmployeeInput;
import com.graphql.dto.AddressDto;
import com.graphql.dto.response.EmployeeResponse;
import com.graphql.dto.response.DeleteResponse;
import com.graphql.entity.Employee;
import com.graphql.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

/**
 * GraphQL Controller for Employee management operations.
 * Provides queries and mutations for CRUD operations on employees.
 */
@Controller
@Validated
public class EmployeeController {
    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);
    
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
        logger.info("EmployeeController initialized successfully");
    }

    // Query Mappings
    
    /**
     * Retrieves all employees with their addresses.
     * @return List of all employees
     */
    @QueryMapping
    public List<Employee> getAllEmployees() {
        logger.debug("Received request to get all employees");
        try {
            List<Employee> employees = employeeService.getAllEmployees();
            logger.info("Successfully retrieved {} employees", employees.size());
            return employees;
        } catch (Exception e) {
            logger.error("Error retrieving all employees: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Retrieves a specific employee by ID.
     * @param id Employee ID (must be positive)
     * @return Employee if found, null otherwise
     */
    @QueryMapping
    public Employee getEmployeeById(@Argument @NotNull @Positive Long id) {
        logger.debug("Received request to get employee with ID: {}", id);
        try {
            Employee employee = employeeService.getEmployeeById(id).orElse(null);
            if (employee != null) {
                logger.info("Successfully retrieved employee with ID: {}", id);
            } else {
                logger.warn("Employee not found with ID: {}", id);
            }
            return employee;
        } catch (Exception e) {
            logger.error("Error retrieving employee with ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Retrieves employees by role.
     * @param role Employee role
     * @return List of employees with the specified role
     */
    @QueryMapping
    public List<Employee> getEmployeesByRole(@Argument @NotNull String role) {
        logger.debug("Received request to get employees by role: {}", role);
        try {
            List<Employee> employees = employeeService.getEmployeesByRole(role);
            logger.info("Successfully retrieved {} employees with role: {}", employees.size(), role);
            return employees;
        } catch (Exception e) {
            logger.error("Error retrieving employees by role {}: {}", role, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Searches employees by name (first name, last name, or full name).
     * @param searchTerm Search term for employee names
     * @return List of matching employees
     */
    @QueryMapping
    public List<Employee> searchEmployeesByName(@Argument @NotNull String searchTerm) {
        logger.debug("Received request to search employees by name: {}", searchTerm);
        try {
            List<Employee> employees = employeeService.searchEmployeesByName(searchTerm);
            logger.info("Successfully found {} employees matching search term: {}", employees.size(), searchTerm);
            return employees;
        } catch (Exception e) {
            logger.error("Error searching employees by name {}: {}", searchTerm, e.getMessage(), e);
            throw e;
        }
    }

    // Mutation Mappings
    
    /**
     * Creates a new employee.
     * @param input Employee creation data (validated)
     * @return EmployeeResponse with success/error status
     */
    @MutationMapping
    public EmployeeResponse createEmployee(@Argument("input") @Valid @NotNull CreateEmployeeInput input) {
        logger.debug("Received request to create employee with email: {}", 
                    input != null ? input.email() : "null");
        try {
            EmployeeResponse response = employeeService.createEmployee(input);
            if (response.isSuccess()) {
                logger.info("Successfully created employee with ID: {} and email: {}", response.getData().id(), response.getData().email());
            } else {
                logger.warn("Failed to create employee: {}", response.getMessage());
            }
            return response;
        } catch (Exception e) {
            logger.error("Error creating employee: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Updates an existing employee.
     * @param id Employee ID (must be positive)
     * @param input Employee update data (validated)
     * @return EmployeeResponse with success/error status
     */
    @MutationMapping
    public EmployeeResponse updateEmployee(@Argument @NotNull @Positive Long id, 
                                         @Argument("input") @Valid @NotNull UpdateEmployeeInput input) {
        logger.debug("Received request to update employee with ID: {}", id);
        try {
            EmployeeResponse response = employeeService.updateEmployee(id, input);
            if (response.isSuccess()) {
                logger.info("Successfully updated employee with ID: {}", id);
            } else {
                logger.warn("Failed to update employee with ID {}: {}", id, response.getMessage());
            }
            return response;
        } catch (Exception e) {
            logger.error("Error updating employee with ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Deletes an employee by ID.
     * @param id Employee ID (must be positive)
     * @return DeleteResponse with success/error status
     */
    @MutationMapping
    public DeleteResponse deleteEmployee(@Argument @NotNull @Positive Long id) {
        logger.debug("Received request to delete employee with ID: {}", id);
        try {
            DeleteResponse response = employeeService.deleteEmployee(id);
            if (response.isSuccess()) {
                logger.info("Successfully deleted employee with ID: {}", id);
            } else {
                logger.warn("Failed to delete employee with ID {}: {}", id, response.getMessage());
            }
            return response;
        } catch (Exception e) {
            logger.error("Error deleting employee with ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Updates an employee's address.
     * @param employeeId Employee ID (must be positive)
     * @param address New address data (validated)
     * @return EmployeeResponse with success/error status
     */
    @MutationMapping
    public EmployeeResponse updateEmployeeAddress(@Argument @NotNull @Positive Long employeeId, 
                                                @Argument @Valid @NotNull AddressDto address) {
        logger.debug("Received request to update address for employee ID: {}", employeeId);
        try {
            EmployeeResponse response = employeeService.updateEmployeeAddress(employeeId, address);
            if (response.isSuccess()) {
                logger.info("Successfully updated address for employee with ID: {}", employeeId);
            } else {
                logger.warn("Failed to update address for employee with ID {}: {}", employeeId, response.getMessage());
            }
            return response;
        } catch (Exception e) {
            logger.error("Error updating address for employee with ID {}: {}", employeeId, e.getMessage(), e);
            throw e;
        }
    }
}
