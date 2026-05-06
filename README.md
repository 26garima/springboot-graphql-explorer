# Spring Boot GraphQL Explorer

An end-to-end Spring Boot GraphQL sample using a project tracker domain. It shows when GraphQL is useful: clients can ask for exactly the project, task, and assignee fields they need without separate REST endpoints for every response shape.

## Run

```bash
./mvnw spring-boot:run
```

If you do not have the Maven wrapper yet, use local Maven:

```bash
mvn spring-boot:run
```

Open:

- GraphiQL: http://localhost:8080/graphiql
- GraphQL endpoint: http://localhost:8080/graphql
- H2 console: http://localhost:8080/h2-console

H2 settings:

- JDBC URL: `jdbc:h2:mem:projecttracker`
- User: `sa`
- Password: leave blank

## Try Queries

Fetch active projects with nested tasks and assignees:

```graphql
query {
  projects(status: ACTIVE) {
    id
    name
    status
    tasks {
      id
      title
      status
      priority
      assignee {
        name
        role
      }
    }
  }
}
```

Fetch only lightweight project fields:

```graphql
query {
  projects {
    id
    name
    status
  }
}
```

Filter tasks:

```graphql
query {
  tasks(status: TODO) {
    id
    title
    dueDate
    project {
      name
    }
    assignee {
      email
    }
  }
}
```

Create a project:

```graphql
mutation {
  createProject(input: {
    name: "Billing Portal",
    description: "Expose invoices and payment methods",
    status: PLANNED
  }) {
    id
    name
    status
  }
}
```

Create a task:

```graphql
mutation {
  createTask(input: {
    title: "Add billing export",
    description: "Let finance download monthly invoice data",
    priority: HIGH,
    dueDate: "2026-06-15",
    projectId: 1,
    assigneeId: 2
  }) {
    id
    title
    status
    assignee {
      name
    }
  }
}
```

Assign a task:

```graphql
mutation {
  assignTask(taskId: 1, userId: 3) {
    id
    title
    assignee {
      name
      email
    }
  }
}
```

Update task status:

```graphql
mutation {
  updateTaskStatus(taskId: 1, status: IN_PROGRESS) {
    id
    title
    status
  }
}
```

## cURL Example

```bash
curl -X POST http://localhost:8080/graphql \
  -H 'Content-Type: application/json' \
  -d '{"query":"query { projects { id name status tasks { title assignee { name } } } }"}'
```

## Test

```bash
./mvnw test
```

Or:

```bash
mvn test
```
