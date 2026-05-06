package com.example.projecttracker.graphql;

import com.example.projecttracker.domain.Project;
import com.example.projecttracker.domain.ProjectStatus;
import com.example.projecttracker.domain.Task;
import com.example.projecttracker.domain.TaskStatus;
import com.example.projecttracker.domain.User;
import com.example.projecttracker.service.ProjectTrackerService;
import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

@Controller
public class ProjectTrackerGraphQlController {

    private final ProjectTrackerService service;

    public ProjectTrackerGraphQlController(ProjectTrackerService service) {
        this.service = service;
    }

    @QueryMapping
    public List<Project> projects(@Argument ProjectStatus status) {
        return service.projects(status);
    }

    @QueryMapping
    public Project project(@Argument Long id) {
        return service.project(id);
    }

    @QueryMapping
    public List<Task> tasks(@Argument Long projectId, @Argument TaskStatus status, @Argument Long assigneeId) {
        return service.tasks(projectId, status, assigneeId);
    }

    @QueryMapping
    public Task task(@Argument Long id) {
        return service.task(id);
    }

    @QueryMapping
    public List<User> users() {
        return service.users();
    }

    @QueryMapping
    public User user(@Argument Long id) {
        return service.user(id);
    }

    @MutationMapping
    public Project createProject(@Argument CreateProjectInput input) {
        return service.createProject(input);
    }

    @MutationMapping
    public Task createTask(@Argument CreateTaskInput input) {
        return service.createTask(input);
    }

    @MutationMapping
    public Task assignTask(@Argument Long taskId, @Argument Long userId) {
        return service.assignTask(taskId, userId);
    }

    @MutationMapping
    public Task updateTaskStatus(@Argument Long taskId, @Argument TaskStatus status) {
        return service.updateTaskStatus(taskId, status);
    }

    @SchemaMapping(typeName = "Project", field = "tasks")
    public List<Task> tasks(Project project) {
        return service.tasksForProject(project);
    }

    @SchemaMapping(typeName = "Task", field = "project")
    public Project project(Task task) {
        return service.projectForTask(task);
    }

    @SchemaMapping(typeName = "Task", field = "assignee")
    public User assignee(Task task) {
        return service.assigneeForTask(task);
    }
}
