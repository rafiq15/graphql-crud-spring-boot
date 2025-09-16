package com.graphql.dto.response;

public record EmployeeResponseRecord(Long id, String firstName, String lastName, String email, String role,
                                     AddressResponse address) {
}
