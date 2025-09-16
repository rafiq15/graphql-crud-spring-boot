# GraphQL CRUD API - Employee Management

This is a Spring Boot application that provides a GraphQL API for managing employees and their addresses.

## Features

- Complete CRUD operations for Employee entities
- Address management integrated with employees
- GraphQL schema with queries, mutations, and subscriptions
- PostgreSQL database integration
- Lombok for reduced boilerplate code

## GraphQL Schema

The API provides the following operations:

### Queries

1. **Get All Employees**
```graphql
query {
  getAllEmployees {
    id
    firstName
    lastName
    email
    role
    address {
      street
      city
      state
      zipCode
    }
    createdAt
  }
}
```

2. **Get Employee by ID**
```graphql
query {
  getEmployeeById(id: "1") {
    id
    firstName
    lastName
    email
    role
    address {
      street
      city
      state
      zipCode
    }
  }
}
```

3. **Get Employees by Role**
```graphql
query {
  getEmployeesByRole(role: "Software Engineer") {
    id
    firstName
    lastName
    email
    role
  }
}
```

4. **Search Employees by Name**
```graphql
query {
  searchEmployeesByName(searchTerm: "John") {
    id
    firstName
    lastName
    email
    role
  }
}
```

### Mutations

1. **Create Employee**
```graphql
mutation {
  createEmployee(input: {
    firstName: "John"
    lastName: "Doe"
    email: "john.doe@example.com"
    role: "Software Engineer"
    address: {
      street: "123 Main St"
      city: "New York"
      state: "NY"
      zipCode: "10001"
    }
  }) {
    id
    firstName
    lastName
    email
    role
    address {
      street
      city
      state
      zipCode
    }
  }
}
```

2. **Update Employee**
```graphql
mutation {
  updateEmployee(id: "1", input: {
    firstName: "Jane"
    lastName: "Smith"
    email: "jane.smith@example.com"
    role: "Senior Software Engineer"
    address: {
      street: "456 Oak Ave"
      city: "San Francisco"
      state: "CA"
      zipCode: "94102"
    }
  }) {
    id
    firstName
    lastName
    email
    role
    address {
      street
      city
      state
      zipCode
    }
  }
}
```

3. **Delete Employee**
```graphql
mutation {
  deleteEmployee(id: "1")
}
```

4. **Update Employee Address**
```graphql
mutation {
  updateEmployeeAddress(employeeId: "1", address: {
    street: "789 Pine St"
    city: "Seattle"
    state: "WA"
    zipCode: "98101"
  }) {
    id
    firstName
    lastName
    address {
      street
      city
      state
      zipCode
    }
  }
}
```

## Setup and Running

1. Make sure PostgreSQL is running on localhost:5432
2. Create a database named `employee_db`
3. Update database credentials in `application.yaml` if needed
4. Run the application:
   ```bash
   ./gradlew bootRun
   ```

## GraphQL Endpoint

- **URL**: `http://localhost:8080/graphql`
- **GraphiQL**: `http://localhost:8080/graphiql` (if enabled)

## Database Schema

The application will automatically create the following tables:
- `employees` - stores employee information
- `addresses` - stores address information
- Both tables include audit fields (created_at, updated_at, created_by, updated_by)

## Dependencies

- Spring Boot 3.5.5
- Spring Boot Starter GraphQL
- Spring Data JPA
- PostgreSQL Driver
- Lombok
- GraphQL Extended Scalars (for DateTime support)
