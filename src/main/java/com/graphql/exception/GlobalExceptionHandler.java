package com.graphql.exception;

import com.graphql.dto.response.EmployeeResponse;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class GlobalExceptionHandler extends DataFetcherExceptionResolverAdapter {

    @GraphQlExceptionHandler
    public EmployeeResponse handleEmployeeNotFoundException(EmployeeNotFoundException ex) {
        log.error("Employee not found: {}", ex.getMessage());
        return EmployeeResponse.notFound(ex.getMessage());
    }

    @GraphQlExceptionHandler
    public EmployeeResponse handleEmployeeAlreadyExistsException(EmployeeAlreadyExistsException ex) {
        log.error("Employee already exists: {}", ex.getMessage());
        return EmployeeResponse.error(ex.getMessage());
    }

    @GraphQlExceptionHandler
    public EmployeeResponse handleDatabaseOperationException(DatabaseOperationException ex) {
        log.error("Database operation failed: {}", ex.getMessage());
        return EmployeeResponse.error(ex.getMessage());
    }

    @GraphQlExceptionHandler
    public EmployeeResponse handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        log.error("Data integrity violation: {}", ex.getMessage());
        String message = "Data integrity violation - possibly duplicate entry";
        if (ex.getMessage().contains("email")) {
            message = "Email address already exists";
        }
        return EmployeeResponse.error(message);
    }

    @GraphQlExceptionHandler
    public EmployeeResponse handleConstraintViolationException(ConstraintViolationException ex) {
        log.error("Validation constraint violation: {}", ex.getMessage());
        
        // Extract meaningful validation messages
        String errorMessage = ex.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        
        return EmployeeResponse.error("Validation failed: " + errorMessage);
    }

    @GraphQlExceptionHandler
    public EmployeeResponse handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        log.error("Method argument validation failed: {}", ex.getMessage());
        
        // Extract field validation errors
        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        
        return EmployeeResponse.error("Validation failed: " + errorMessage);
    }

    @GraphQlExceptionHandler
    public EmployeeResponse handleIllegalArgumentException(IllegalArgumentException ex) {
        log.error("Invalid argument: {}", ex.getMessage());
        return EmployeeResponse.error("Invalid input: " + ex.getMessage());
    }

    @GraphQlExceptionHandler
    public GraphQLError handleGenericException(Exception ex, DataFetchingEnvironment env) {
        log.error("Unexpected exception occurred: {}", ex.getMessage(), ex);
        
        return GraphqlErrorBuilder.newError()
                .message("Internal server error: " + ex.getMessage())
                .path(env.getExecutionStepInfo().getPath())
                .location(env.getField().getSourceLocation())
                .build();
    }

    // Override method to handle validation exceptions that occur before GraphQL handlers
    @Override
    protected List<GraphQLError> resolveToMultipleErrors(Throwable ex, DataFetchingEnvironment env) {
        if (ex instanceof ConstraintViolationException constraintEx) {
            log.error("Constraint violation in GraphQL request: {}", ex.getMessage());
            
            String errorMessage = constraintEx.getConstraintViolations()
                    .stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining("; "));
            
            return List.of(GraphqlErrorBuilder.newError()
                    .message("Validation failed: " + errorMessage)
                    .path(env.getExecutionStepInfo().getPath())
                    .location(env.getField().getSourceLocation())
                    .build());
        }
        
        if (ex instanceof BindException bindEx) {
            log.error("Binding exception in GraphQL request: {}", ex.getMessage());
            
            String errorMessage = bindEx.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .collect(Collectors.joining("; "));
            
            return List.of(GraphqlErrorBuilder.newError()
                    .message("Validation failed: " + errorMessage)
                    .path(env.getExecutionStepInfo().getPath())
                    .location(env.getField().getSourceLocation())
                    .build());
        }
        
        return super.resolveToMultipleErrors(ex, env);
    }
}