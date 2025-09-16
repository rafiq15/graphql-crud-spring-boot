package com.graphql.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for creating a new employee.
 * Contains all required fields for employee creation.
 */
public record CreateEmployeeInput(
        
        @NotBlank(message = "First name is required")
        @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
        String firstName,
        
        @NotBlank(message = "Last name is required")
        @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
        String lastName,
        
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,
        
        @NotBlank(message = "Role is required")
        @Size(min = 2, max = 50, message = "Role must be between 2 and 50 characters")
        String role,
        
        @Valid
        AddressDto address
) {
    
    /**
     * Returns a normalized version of the email (lowercase, trimmed).
     */
    public String normalizedEmail() {
        return email != null ? email.trim().toLowerCase() : null;
    }
    
    /**
     * Returns trimmed first name.
     */
    public String trimmedFirstName() {
        return firstName != null ? firstName.trim() : null;
    }
    
    /**
     * Returns trimmed last name.
     */
    public String trimmedLastName() {
        return lastName != null ? lastName.trim() : null;
    }
    
    /**
     * Returns trimmed role.
     */
    public String trimmedRole() {
        return role != null ? role.trim() : null;
    }
    
    /**
     * Checks if address information is provided.
     */
    public boolean hasAddress() {
        return address != null;
    }
}
