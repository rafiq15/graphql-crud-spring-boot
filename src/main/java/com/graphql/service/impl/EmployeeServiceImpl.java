package com.graphql.service.impl;

import com.graphql.dto.CreateEmployeeInput;
import com.graphql.dto.UpdateEmployeeInput;
import com.graphql.dto.AddressDto;
import com.graphql.dto.mapper.EmployeeMapper;
import com.graphql.dto.response.EmployeeResponse;
import com.graphql.dto.response.DeleteResponse;
import com.graphql.entity.Address;
import com.graphql.entity.Employee;
import com.graphql.exception.EmployeeNotFoundException;
import com.graphql.exception.EmployeeAlreadyExistsException;
import com.graphql.exception.DatabaseOperationException;
import com.graphql.repository.EmployeeRepository;
import com.graphql.service.EmployeeService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public EmployeeResponse createEmployee(CreateEmployeeInput input) {
        try {
            // Check if employee with email already exists (optimized query)
            String normalizedEmail = input.normalizedEmail();
            if (employeeRepository.existsByEmail(normalizedEmail)) {
                return EmployeeResponse.error("Employee with email '" + input.email() + "' already exists");
            }

            Employee employee = employeeMapper.toEntity(input);

            Employee savedEmployee = employeeRepository.save(employee);
            return EmployeeResponse.success(employeeMapper.toResponse(savedEmployee), "Employee created successfully");

        } catch (EmployeeAlreadyExistsException e) {
            return EmployeeResponse.error(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            return EmployeeResponse.error("Failed to create employee: Email already exists or data constraint violation");
        } catch (Exception e) {
            return EmployeeResponse.error("Failed to create employee: " + e.getMessage());
        }
    }

    @Override
    public List<Employee> getAllEmployees() {
        try {
            return employeeRepository.findAllWithAddress();
        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to retrieve employees: " + e.getMessage());
        }
    }

    @Override
    public Optional<Employee> getEmployeeById(Long id) {
        try {
            // ID validation is handled by Jakarta validation annotations in the controller layer
            return employeeRepository.findByIdWithAddress(id);
        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to retrieve employee: " + e.getMessage());
        }
    }

    @Override
    public List<Employee> getEmployeesByRole(String role) {
        try {
            if (role == null || role.trim().isEmpty()) {
                throw new IllegalArgumentException("Role cannot be null or empty");
            }
            return employeeRepository.findByRoleWithAddress(role.trim());
        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to retrieve employees by role: " + e.getMessage());
        }
    }

    @Override
    public List<Employee> searchEmployeesByName(String searchTerm) {
        try {
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                throw new IllegalArgumentException("Search term cannot be null or empty");
            }
            // Use optimized query that also handles full name search
            return employeeRepository.findByNameContaining(searchTerm.trim());
        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to search employees: " + e.getMessage());
        }
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, UpdateEmployeeInput input) {
        try {
            // Jakarta validation is handled at controller level via @Valid annotation

            // Find existing employee with optimized fetch
            Employee employee = employeeRepository.findByIdWithAddress(id)
                    .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id: " + id));

            boolean hasChanges = false;

            // Update fields efficiently using DTO helper methods - only if changed
            if (input.hasValidStringField(input.firstName()) &&
                    !input.trimmedFirstName().equals(employee.getFirstName())) {
                employee.setFirstName(input.trimmedFirstName());
                hasChanges = true;
            }

            if (input.hasValidStringField(input.lastName()) &&
                    !input.trimmedLastName().equals(employee.getLastName())) {
                employee.setLastName(input.trimmedLastName());
                hasChanges = true;
            }

            if (input.hasValidStringField(input.email())) {
                String normalizedEmail = input.normalizedEmail();
                if (!normalizedEmail.equals(employee.getEmail())) {
                    // Check for email uniqueness (excluding current employee)
                    if (employeeRepository.existsByEmailAndIdNot(normalizedEmail, id)) {
                        throw new EmployeeAlreadyExistsException("Email '" + input.email() + "' is already in use by another employee");
                    }
                    employee.setEmail(normalizedEmail);
                    hasChanges = true;
                }
            }

            if (input.hasValidStringField(input.role()) &&
                    !input.trimmedRole().equals(employee.getRole())) {
                employee.setRole(input.trimmedRole());
                hasChanges = true;
            }

            // Update address efficiently
            if (input.hasAddress()) {
                hasChanges |= updateAddressFields(employee, input.address());
            }

            if (!hasChanges) {
                return EmployeeResponse.success(employeeMapper.toResponse((employee)), "No changes detected, employee not updated");
            }

            Employee updatedEmployee = employeeRepository.save(employee);
            //return EmployeeResponse.success(updatedEmployee, "Employee updated successfully");

            return EmployeeResponse.success(employeeMapper.toResponse(updatedEmployee), "Employee updated successfully");
        } catch (EmployeeNotFoundException | EmployeeAlreadyExistsException e) {
            return EmployeeResponse.error(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            return EmployeeResponse.error("Failed to update employee: Email already exists");
        } catch (Exception e) {
            return EmployeeResponse.error("Failed to update employee: " + e.getMessage());
        }
    }

    private boolean updateAddressFields(Employee employee, AddressDto addressDto) {
        boolean addressChanged = false;

        if (employee.getAddress() == null) {
            employee.setAddress(Address.builder()
                    .street(addressDto.trimmedStreet())
                    .city(addressDto.trimmedCity())
                    .state(addressDto.trimmedState())
                    .zipCode(addressDto.trimmedZipCode())
                    .build());
            addressChanged = true;
        } else {
            Address address = employee.getAddress();
            if (!addressDto.trimmedStreet().equals(address.getStreet())) {
                address.setStreet(addressDto.trimmedStreet());
                addressChanged = true;
            }
            if (!addressDto.trimmedCity().equals(address.getCity())) {
                address.setCity(addressDto.trimmedCity());
                addressChanged = true;
            }
            if (!addressDto.trimmedState().equals(address.getState())) {
                address.setState(addressDto.trimmedState());
                addressChanged = true;
            }
            if (!addressDto.trimmedZipCode().equals(address.getZipCode())) {
                address.setZipCode(addressDto.trimmedZipCode());
                addressChanged = true;
            }
        }

        return addressChanged;
    }

    @Override
    public DeleteResponse deleteEmployee(Long id) {
        try {
            // ID validation is handled by Jakarta validation annotations in the controller layer

            if (!employeeRepository.existsById(id)) {
                return DeleteResponse.notFound("Employee not found with id: " + id);
            }

            employeeRepository.deleteById(id);
            return DeleteResponse.success("Employee deleted successfully");

        } catch (Exception e) {
            return DeleteResponse.error("Failed to delete employee: " + e.getMessage());
        }
    }

    @Override
    public EmployeeResponse updateEmployeeAddress(Long employeeId, AddressDto addressDto) {
        try {
            Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
            if (employeeOpt.isEmpty()) {
                throw new EmployeeNotFoundException("Employee not found with id: " + employeeId);
            }

            Employee employee = employeeOpt.get();
            updateAddressFields(employee, addressDto);

            Employee updatedEmployee = employeeRepository.save(employee);
            return EmployeeResponse.success(employeeMapper.toResponse(updatedEmployee), "Employee address updated successfully");

        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to update employee address: " + e.getMessage());
        }
    }


}
