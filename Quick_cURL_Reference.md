# Quick cURL Reference for GraphQL Employee API

## Server: http://localhost:9491/graphql

### 1. Get All Employees
```bash
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{"query": "query { getAllEmployees { id firstName lastName email role } }"}'
```

### 2. Create Employee
```bash
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($input: CreateEmployeeInput!) { createEmployee(input: $input) { id firstName lastName email role address { street city state zipCode } } }",
    "variables": {
      "input": {
        "firstName": "John",
        "lastName": "Doe", 
        "email": "john.doe@example.com",
        "role": "Software Engineer",
        "address": {
          "street": "123 Main St",
          "city": "New York", 
          "state": "NY",
          "zipCode": "10001"
        }
      }
    }
  }'
```

### 3. Get Employee by ID
```bash
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "query($id: ID!) { getEmployeeById(id: $id) { id firstName lastName email role address { street city state zipCode } } }",
    "variables": {"id": "1"}
  }'
```

### 4. Update Employee
```bash
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($id: ID!, $input: UpdateEmployeeInput!) { updateEmployee(id: $id, input: $input) { id firstName lastName email role } }",
    "variables": {
      "id": "1",
      "input": {"role": "Senior Software Engineer"}
    }
  }'
```

### 5. Delete Employee
```bash
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($id: ID!) { deleteEmployee(id: $id) }",
    "variables": {"id": "1"}
  }'
```

### 6. Search Employees
```bash
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "query($searchTerm: String!) { searchEmployeesByName(searchTerm: $searchTerm) { id firstName lastName email role } }",
    "variables": {"searchTerm": "John"}
  }'
```

## Quick Test Sequence
```bash
# 1. Create
curl -X POST http://localhost:9491/graphql -H 'Content-Type: application/json' -d '{"query": "mutation { createEmployee(input: {firstName: \"Test\", lastName: \"User\", email: \"test@example.com\", role: \"Developer\"}) { id firstName lastName email } }"}'

# 2. Read All
curl -X POST http://localhost:9491/graphql -H 'Content-Type: application/json' -d '{"query": "query { getAllEmployees { id firstName lastName email role } }"}'

# 3. Update (use ID from step 1)
curl -X POST http://localhost:9491/graphql -H 'Content-Type: application/json' -d '{"query": "mutation { updateEmployee(id: \"1\", input: {role: \"Senior Developer\"}) { id role } }"}'

# 4. Delete
curl -X POST http://localhost:9491/graphql -H 'Content-Type: application/json' -d '{"query": "mutation { deleteEmployee(id: \"1\") }"}'
```

## Browser Testing
GraphiQL Interface: http://localhost:9491/graphiql
