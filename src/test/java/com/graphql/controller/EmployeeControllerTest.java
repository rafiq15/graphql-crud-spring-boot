package com.graphql.controller;

import com.graphql.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    @Test
    void shouldGetAllEmployees() {
        // Given
        when(employeeService.getAllEmployees()).thenReturn(Collections.emptyList());

        // When
        List result = employeeController.getAllEmployees();

        // Then
        assertNotNull(result);
    }
}
