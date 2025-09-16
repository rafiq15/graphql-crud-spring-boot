# GraphQL Employee Management API - Postman/cURL Collection

Base URL: `http://localhost:9491/graphql`

## Prerequisites
- Server running on port 9491
- PostgreSQL database `employee_db` available
- Content-Type: `application/json`

---

## 1. QUERIES

### 1.1 Get All Employees
```bash
curl -X POST \
  http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "query { getAllEmployees { id firstName lastName email role address { id street city state zipCode } createdAt updatedAt } }"
  }'
```

### 1.2 Get Employee by ID
```bash
curl -X POST \
  http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "query($id: ID!) { getEmployeeById(id: $id) { id firstName lastName email role address { id street city state zipCode } createdAt updatedAt } }",
    "variables": {
      "id": "1"
    }
  }'
```

### 1.3 Get Employees by Role
```bash
curl -X POST \
  http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "query($role: String!) { getEmployeesByRole(role: $role) { id firstName lastName email role address { street city state zipCode } } }",
    "variables": {
      "role": "Software Engineer"
    }
  }'
```

### 1.4 Search Employees by Name
```bash
curl -X POST \
  http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "query($searchTerm: String!) { searchEmployeesByName(searchTerm: $searchTerm) { id firstName lastName email role } }",
    "variables": {
      "searchTerm": "John"
    }
  }'
```

---

## 2. MUTATIONS

### 2.1 Create Employee (with Address)
```bash
curl -X POST \
  http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($input: CreateEmployeeInput!) { createEmployee(input: $input) { id firstName lastName email role address { id street city state zipCode } createdAt } }",
    "variables": {
      "input": {
        "firstName": "John",
        "lastName": "Doe",
        "email": "john.doe@example.com",
        "role": "Software Engineer",
        "address": {
          "street": "123 Main Street",
          "city": "New York",
          "state": "NY",
          "zipCode": "10001"
        }
      }
    }
  }'
```

### 2.2 Create Employee (without Address)
```bash
curl -X POST \
  http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($input: CreateEmployeeInput!) { createEmployee(input: $input) { id firstName lastName email role createdAt } }",
    "variables": {
      "input": {
        "firstName": "Jane",
        "lastName": "Smith",
        "email": "jane.smith@example.com",
        "role": "Product Manager"
      }
    }
  }'
```

### 2.3 Update Employee
```bash
curl -X POST \
  http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($id: ID!, $input: UpdateEmployeeInput!) { updateEmployee(id: $id, input: $input) { id firstName lastName email role address { street city state zipCode } updatedAt } }",
    "variables": {
      "id": "1",
      "input": {
        "firstName": "John",
        "lastName": "Smith",
        "email": "john.smith@example.com",
        "role": "Senior Software Engineer",
        "address": {
          "street": "456 Oak Avenue",
          "city": "San Francisco",
          "state": "CA",
          "zipCode": "94102"
        }
      }
    }
  }'
```

### 2.4 Update Employee (Partial Update)
```bash
curl -X POST \
  http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($id: ID!, $input: UpdateEmployeeInput!) { updateEmployee(id: $id, input: $input) { id firstName lastName email role updatedAt } }",
    "variables": {
      "id": "1",
      "input": {
        "role": "Team Lead"
      }
    }
  }'
```

### 2.5 Update Employee Address Only
```bash
curl -X POST \
  http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($employeeId: ID!, $address: AddressInput!) { updateEmployeeAddress(employeeId: $employeeId, address: $address) { id firstName lastName address { street city state zipCode } } }",
    "variables": {
      "employeeId": "1",
      "address": {
        "street": "789 Pine Street",
        "city": "Seattle",
        "state": "WA",
        "zipCode": "98101"
      }
    }
  }'
```

### 2.6 Delete Employee
```bash
curl -X POST \
  http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mutation($id: ID!) { deleteEmployee(id: $id) }",
    "variables": {
      "id": "1"
    }
  }'
```

---

## 3. POSTMAN COLLECTION SETUP

### 3.1 Environment Variables
Create a Postman environment with these variables:
- `baseUrl`: `http://localhost:9491`
- `graphqlEndpoint`: `{{baseUrl}}/graphql`
- `employeeId`: `1` (update after creating employees)

### 3.2 Common Headers
All requests should include:
```
Content-Type: application/json
Accept: application/json
```

### 3.3 Sample Postman Request Setup

**Method**: POST
**URL**: `{{graphqlEndpoint}}`
**Headers**:
```
Content-Type: application/json
```

**Body** (raw JSON):
```json
{
  "query": "query { getAllEmployees { id firstName lastName email role } }",
  "variables": {}
}
```

---

## 4. TESTING SCENARIOS

### 4.1 Complete CRUD Test Sequence
```bash
# 1. Create an employee
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{"query": "mutation { createEmployee(input: {firstName: \"Test\", lastName: \"User\", email: \"test@example.com\", role: \"Developer\", address: {street: \"123 Test St\", city: \"Test City\", state: \"TS\", zipCode: \"12345\"}}) { id firstName lastName email } }"}'

# 2. Get all employees (should include the new one)
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{"query": "query { getAllEmployees { id firstName lastName email role } }"}'

# 3. Update the employee (use the ID from step 1)
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{"query": "mutation { updateEmployee(id: \"1\", input: {role: \"Senior Developer\"}) { id firstName lastName role } }"}'

# 4. Delete the employee
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{"query": "mutation { deleteEmployee(id: \"1\") }"}'
```

### 4.2 Error Testing
```bash
# Test with invalid ID
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{"query": "query { getEmployeeById(id: \"999\") { id firstName lastName } }"}'

# Test with missing required fields
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{"query": "mutation { createEmployee(input: {firstName: \"Test\"}) { id } }"}'
```

---

## 5. GRAPHIQL BROWSER TESTING

You can also test using the GraphiQL interface:
- URL: `http://localhost:9491/graphiql`
- No authentication required
- Interactive query builder and documentation explorer

---

## 6. POSTMAN PRE-REQUEST SCRIPTS

For dynamic testing, you can use this pre-request script in Postman:

```javascript
// Generate random test data
pm.environment.set("randomFirstName", pm.variables.replaceIn("{{$randomFirstName}}"));
pm.environment.set("randomLastName", pm.variables.replaceIn("{{$randomLastName}}"));
pm.environment.set("randomEmail", pm.variables.replaceIn("{{$randomEmail}}"));
pm.environment.set("randomJobTitle", pm.variables.replaceIn("{{$randomJobTitle}}"));
```

## 7. POSTMAN TEST SCRIPTS

Add these test scripts to validate responses:

```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response has data", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('data');
});

pm.test("No GraphQL errors", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.errors).to.be.undefined;
});

// For create mutations, save the ID for future requests
if (pm.response.json().data && pm.response.json().data.createEmployee) {
    pm.environment.set("employeeId", pm.response.json().data.createEmployee.id);
}
```

---

**Note**: Make sure your Spring Boot application is running on port 9491 before executing these commands.
