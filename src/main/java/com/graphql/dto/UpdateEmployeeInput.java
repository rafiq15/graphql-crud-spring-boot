package com.graphql.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for updating an existing employee.
 * All fields are optional for partial updates.
 */
public record UpdateEmployeeInput(
        
        @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
        String firstName,
        
        @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
        String lastName,
        
        @Email(message = "Email must be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,
        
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
     * Returns trimmed first name if provided.
     */
    public String trimmedFirstName() {
        return firstName != null ? firstName.trim() : null;
    }
    
    /**
     * Returns trimmed last name if provided.
     */
    public String trimmedLastName() {
        return lastName != null ? lastName.trim() : null;
    }
    
    /**
     * Returns trimmed role if provided.
     */
    public String trimmedRole() {
        return role != null ? role.trim() : null;
    }
    
    /**
     * Checks if address information is provided for update.
     */
    public boolean hasAddress() {
        return address != null;
    }
    
    /**
     * Checks if any field is provided for update.
     */
    public boolean hasAnyField() {
        return firstName != null || lastName != null || 
               email != null || role != null || address != null;
    }
    
    /**
     * Checks if only non-null and non-empty string fields are provided.
     */
    public boolean hasValidStringField(String field) {
        return field != null && !field.trim().isEmpty();
    }
}
