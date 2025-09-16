# Updated GraphQL Mutations with Custom API Response

## Server: http://localhost:9491/graphql

### 1. Create Employee (with Custom Response)
```bash
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($input: CreateEmployeeInput!) { createEmployee(input: $input) { success message employee { id firstName lastName email role address { street city state zipCode } createdAt } timestamp code } }",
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

**Expected Response:**
```json
{
  "data": {
    "createEmployee": {
      "success": true,
      "message": "Employee created successfully",
      "employee": {
        "id": "1",
        "firstName": "John",
        "lastName": "Doe",
        "email": "john.doe@example.com",
        "role": "Software Engineer",
        "address": {
          "street": "123 Main St",
          "city": "New York",
          "state": "NY",
          "zipCode": "10001"
        },
        "createdAt": "2025-09-15 06:21:38"
      },
      "timestamp": "2025-09-15T12:21:38.123",
      "code": 200
    }
  }
}
```

### 2. Update Employee (with Custom Response)
```bash
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($id: ID!, $input: UpdateEmployeeInput!) { updateEmployee(id: $id, input: $input) { success message employee { id firstName lastName email role } timestamp code } }",
    "variables": {
      "id": "1",
      "input": {"role": "Senior Software Engineer"}
    }
  }'
```

### 3. Delete Employee (with Custom Response)
```bash
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($id: ID!) { deleteEmployee(id: $id) { success message deleted timestamp code } }",
    "variables": {"id": "1"}
  }'
```

**Expected Response:**
```json
{
  "data": {
    "deleteEmployee": {
      "success": true,
      "message": "Employee deleted successfully",
      "deleted": true,
      "timestamp": "2025-09-15T12:21:38.123",
      "code": 200
    }
  }
}
```

### 4. Error Response Example (Duplicate Email)
```bash
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($input: CreateEmployeeInput!) { createEmployee(input: $input) { success message employee { id firstName } timestamp code } }",
    "variables": {
      "input": {
        "firstName": "Jane",
        "lastName": "Smith", 
        "email": "john.doe@example.com",
        "role": "Product Manager"
      }
    }
  }'
```

**Expected Error Response:**
```json
{
  "data": {
    "createEmployee": {
      "success": false,
      "message": "Employee with email 'john.doe@example.com' already exists",
      "employee": null,
      "timestamp": "2025-09-15T12:21:38.123",
      "code": 400
    }
  }
}
```

## Benefits of Custom API Response

1. **Consistent Structure**: All mutations return standardized response format
2. **Error Handling**: Proper error messages with codes and timestamps
3. **Success Indication**: Clear boolean flag for success/failure
4. **Detailed Information**: Message, timestamp, and status codes for debugging
5. **Graceful Failures**: No GraphQL errors, all handled within response structure