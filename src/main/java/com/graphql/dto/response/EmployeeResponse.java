package com.graphql.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {

    /**
     * -- GETTER --
     * Checks if the response indicates success.
     */
    private boolean success;
    private String message;
    private EmployeeResponseRecord employee;
    private String timestamp;
    private Integer code;


    public static EmployeeResponse success(EmployeeResponseRecord employee, String message) {
        return EmployeeResponse.builder()
                .success(true)
                .message(message)
                .employee(employee)
                .code(200)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }

    public static EmployeeResponse error(String message) {
        return EmployeeResponse.builder()
                .success(false)
                .message(message)
                .employee(null)
                .code(400)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }

    public static EmployeeResponse notFound(String message) {
        return EmployeeResponse.builder()
                .success(false)
                .message(message)
                .employee(null)
                .code(404)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }

    /**
     * Convenience method to get the employee data.
     * Provides consistent API with other response classes.
     *
     * @return Employee data if success, null otherwise
     */
    public EmployeeResponseRecord getData() {
        return this.employee;
    }

}