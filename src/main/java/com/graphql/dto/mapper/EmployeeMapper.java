package com.graphql.dto.mapper;

import com.graphql.dto.CreateEmployeeInput;
import com.graphql.dto.AddressDto;
import com.graphql.dto.response.EmployeeResponseRecord;
import com.graphql.dto.response.AddressResponse;
import com.graphql.entity.Employee;
import com.graphql.entity.Address;

public interface EmployeeMapper {
    default Employee toEntity(CreateEmployeeInput dto) {
        if (dto == null) {
            return null;
        }

        Employee.EmployeeBuilder<?, ?> employee = Employee.builder()
                .firstName(dto.trimmedFirstName())
                .lastName(dto.trimmedLastName())
                .email(dto.normalizedEmail())
                .role(dto.trimmedRole());

        if (dto.hasAddress()) {
            employee.address(addressDtoToAddress(dto.address()));
        }

        return employee.build();
    }

    default Address addressDtoToAddress(AddressDto addressDto) {
        if (addressDto == null) {
            return null;
        }

        return Address.builder()
                .street(addressDto.trimmedStreet())
                .city(addressDto.trimmedCity())
                .state(addressDto.trimmedState())
                .zipCode(addressDto.trimmedZipCode())
                .build();
    }

    default EmployeeResponseRecord toResponse(Employee entity) {
        if (entity == null) {
            return null;
        }

        AddressResponse addressResponse = null;
        if (entity.getAddress() != null) {
            addressResponse = new AddressResponse(
                    entity.getAddress().getId(),
                    entity.getAddress().getStreet(),
                    entity.getAddress().getCity(),
                    entity.getAddress().getState(),
                    entity.getAddress().getZipCode()
            );
        }

        return new EmployeeResponseRecord(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getRole(),
                addressResponse
        );
    }
}
