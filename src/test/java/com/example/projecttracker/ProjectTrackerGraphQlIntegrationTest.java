package com.example.projecttracker;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;

@SpringBootTest
@AutoConfigureGraphQlTester
class ProjectTrackerGraphQlIntegrationTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @Test
    void fetchesProjectsWithNestedTasksAndAssignees() {
        String document = """
                query {
                  projects(status: ACTIVE) {
                    name
                    status
                    tasks {
                      title
                      assignee {
                        name
                        role
                      }
                    }
                  }
                }
                """;

        graphQlTester.document(document)
                .execute()
                .path("projects[0].name").entity(String.class).isEqualTo("Mobile Launch")
                .path("projects[0].tasks[*].title").entityList(String.class).contains("Design onboarding screens");
    }

    @Test
    void filtersTasksByProjectStatusAndAssignee() {
        Long projectId = graphQlTester.document("{ projects(status: ACTIVE) { id } }")
                .execute()
                .path("projects[0].id").entity(Long.class).get();
        Long assigneeId = graphQlTester.document("{ users { id email } }")
                .execute()
                .path("users[?(@.email == 'leo@example.com')].id").entityList(Long.class).get().getFirst();

        String document = """
                query($projectId: ID!, $assigneeId: ID!) {
                  tasks(projectId: $projectId, status: TODO, assigneeId: $assigneeId) {
                    title
                    status
                    assignee { email }
                  }
                }
                """;

        graphQlTester.document(document)
                .variable("projectId", projectId)
                .variable("assigneeId", assigneeId)
                .execute()
                .path("tasks").entityList(Object.class).hasSize(1)
                .path("tasks[0].title").entity(String.class).isEqualTo("Implement push notifications");
    }

    @Test
    void createsAProject() {
        String document = """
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
                """;

        graphQlTester.document(document)
                .execute()
                .path("createProject.name").entity(String.class).isEqualTo("Billing Portal")
                .path("createProject.status").entity(String.class).isEqualTo("PLANNED");
    }

    @Test
    void createsAssignsAndUpdatesATask() {
        Long projectId = graphQlTester.document("{ projects(status: ACTIVE) { id } }")
                .execute()
                .path("projects[0].id").entity(Long.class).get();
        Long userId = graphQlTester.document("{ users { id email } }")
                .execute()
                .path("users[?(@.email == 'priya@example.com')].id").entityList(Long.class).get().getFirst();

        String createTask = """
                mutation($projectId: ID!) {
                  createTask(input: {
                    title: "Add release checklist",
                    description: "Document manual release checks",
                    priority: MEDIUM,
                    dueDate: "2026-06-15",
                    projectId: $projectId
                  }) {
                    id
                    status
                    assignee { id }
                  }
                }
                """;

        Long taskId = graphQlTester.document(createTask)
                .variable("projectId", projectId)
                .execute()
                .path("createTask.status").entity(String.class).isEqualTo("TODO")
                .path("createTask.assignee").valueIsNull()
                .path("createTask.id").entity(Long.class).get();

        String assignTask = """
                mutation($taskId: ID!, $userId: ID!) {
                  assignTask(taskId: $taskId, userId: $userId) {
                    assignee { email }
                  }
                }
                """;

        graphQlTester.document(assignTask)
                .variable("taskId", taskId)
                .variable("userId", userId)
                .execute()
                .path("assignTask.assignee.email").entity(String.class).isEqualTo("priya@example.com");

        String updateStatus = """
                mutation($taskId: ID!) {
                  updateTaskStatus(taskId: $taskId, status: IN_PROGRESS) {
                    status
                  }
                }
                """;

        graphQlTester.document(updateStatus)
                .variable("taskId", taskId)
                .execute()
                .path("updateTaskStatus.status").entity(String.class).isEqualTo("IN_PROGRESS");
    }

    @Test
    void returnsGraphQlErrorForInvalidIds() {
        String document = """
                mutation {
                  assignTask(taskId: 9999, userId: 1) {
                    id
                  }
                }
                """;

        graphQlTester.document(document)
                .execute()
                .errors()
                .satisfy(errors -> {
                    assertThat(errors).hasSize(1);
                    assertThat(errors.getFirst().getMessage()).contains("Task 9999 was not found");
                });
    }
}
