package com.example.projecttracker.graphql;

import com.example.projecttracker.domain.ProjectStatus;

public record CreateProjectInput(String name, String description, ProjectStatus status) {
}
