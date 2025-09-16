package com.graphql.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for address information.
 * Used in employee creation and updates.
 */
public record AddressDto(
        
        @NotBlank(message = "Street address is required")
        @Size(min = 5, max = 100, message = "Street address must be between 5 and 100 characters")
        String street,
        
        @NotBlank(message = "City is required")
        @Size(min = 2, max = 50, message = "City must be between 2 and 50 characters")
        String city,
        
        @NotBlank(message = "State is required")
        @Size(min = 1, max = 50, message = "State must be between 1 and 50 characters")
        String state,
        
        @NotBlank(message = "Zip code is required")
        @Pattern(regexp = "^\\d{5}(-\\d{4})?$", message = "Zip code must be in format 12345 or 12345-6789")
        String zipCode
) {
    
    /**
     * Returns trimmed street address.
     */
    public String trimmedStreet() {
        return street != null ? street.trim() : null;
    }
    
    /**
     * Returns trimmed city name.
     */
    public String trimmedCity() {
        return city != null ? city.trim() : null;
    }
    
    /**
     * Returns trimmed state name.
     */
    public String trimmedState() {
        return state != null ? state.trim() : null;
    }
    
    /**
     * Returns trimmed zip code.
     */
    public String trimmedZipCode() {
        return zipCode != null ? zipCode.trim() : null;
    }
    
    /**
     * Returns formatted full address as a single string.
     */
    public String getFullAddress() {
        return String.format("%s, %s, %s %s", 
                           trimmedStreet(), trimmedCity(), trimmedState(), trimmedZipCode());
    }
    
    /**
     * Validates that all address fields are provided and not empty.
     */
    public boolean isComplete() {
        return street != null && !street.trim().isEmpty() &&
               city != null && !city.trim().isEmpty() &&
               state != null && !state.trim().isEmpty() &&
               zipCode != null && !zipCode.trim().isEmpty();
    }
}
