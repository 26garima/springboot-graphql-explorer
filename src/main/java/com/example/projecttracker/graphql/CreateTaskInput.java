package com.example.projecttracker.graphql;

import com.example.projecttracker.domain.Priority;

public record CreateTaskInput(String title, String description, Priority priority, String dueDate, Long projectId, Long assigneeId) {
}
