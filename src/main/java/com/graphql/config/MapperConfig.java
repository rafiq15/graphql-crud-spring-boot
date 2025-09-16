package com.graphql.config;

import com.graphql.dto.mapper.EmployeeMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MapperConfig {

    @Bean
    public EmployeeMapper employeeMapper() {
        return new EmployeeMapper() {};
    }
}