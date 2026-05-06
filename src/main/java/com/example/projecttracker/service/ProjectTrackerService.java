package com.example.projecttracker.service;

import com.example.projecttracker.domain.Priority;
import com.example.projecttracker.domain.Project;
import com.example.projecttracker.domain.ProjectStatus;
import com.example.projecttracker.domain.Task;
import com.example.projecttracker.domain.TaskStatus;
import com.example.projecttracker.domain.User;
import com.example.projecttracker.graphql.CreateProjectInput;
import com.example.projecttracker.graphql.CreateTaskInput;
import com.example.projecttracker.repository.ProjectRepository;
import com.example.projecttracker.repository.TaskRepository;
import com.example.projecttracker.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProjectTrackerService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public ProjectTrackerService(ProjectRepository projectRepository, TaskRepository taskRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public List<Project> projects(ProjectStatus status) {
        if (status == null) {
            return projectRepository.findAll();
        }
        return projectRepository.findByStatus(status);
    }

    public Project project(Long id) {
        return projectRepository.findById(id).orElse(null);
    }

    public List<Task> tasks(Long projectId, TaskStatus status, Long assigneeId) {
        if (projectId != null && status != null && assigneeId != null) {
            return taskRepository.findByProjectIdAndStatusAndAssigneeId(projectId, status, assigneeId);
        }
        if (projectId != null && status != null) {
            return taskRepository.findByProjectIdAndStatus(projectId, status);
        }
        if (projectId != null && assigneeId != null) {
            return taskRepository.findByProjectIdAndAssigneeId(projectId, assigneeId);
        }
        if (status != null && assigneeId != null) {
            return taskRepository.findByStatusAndAssigneeId(status, assigneeId);
        }
        if (projectId != null) {
            return taskRepository.findByProjectId(projectId);
        }
        if (status != null) {
            return taskRepository.findByStatus(status);
        }
        if (assigneeId != null) {
            return taskRepository.findByAssigneeId(assigneeId);
        }
        return taskRepository.findAll();
    }

    public Task task(Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    public List<User> users() {
        return userRepository.findAll();
    }

    public User user(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public List<Task> tasksForProject(Project project) {
        return taskRepository.findByProjectId(project.getId());
    }

    public Project projectForTask(Task task) {
        return requireProject(task.getProject().getId());
    }

    public User assigneeForTask(Task task) {
        if (task.getAssignee() == null) {
            return null;
        }
        return requireUser(task.getAssignee().getId());
    }

    @Transactional
    public Project createProject(CreateProjectInput input) {
        ProjectStatus status = input.status() == null ? ProjectStatus.PLANNED : input.status();
        return projectRepository.save(new Project(input.name(), input.description(), status));
    }

    @Transactional
    public Task createTask(CreateTaskInput input) {
        Project project = requireProject(input.projectId());
        User assignee = input.assigneeId() == null ? null : requireUser(input.assigneeId());
        Priority priority = input.priority() == null ? Priority.MEDIUM : input.priority();
        LocalDate dueDate = input.dueDate() == null || input.dueDate().isBlank() ? null : LocalDate.parse(input.dueDate());

        Task task = new Task(input.title(), input.description(), TaskStatus.TODO, priority, dueDate, project, assignee);
        return taskRepository.save(task);
    }

    @Transactional
    public Task assignTask(Long taskId, Long userId) {
        Task task = requireTask(taskId);
        User user = requireUser(userId);
        task.assignTo(user);
        return task;
    }

    @Transactional
    public Task updateTaskStatus(Long taskId, TaskStatus status) {
        Task task = requireTask(taskId);
        task.updateStatus(status);
        return task;
    }

    private Project requireProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project %d was not found".formatted(id)));
    }

    private Task requireTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task %d was not found".formatted(id)));
    }

    private User requireUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User %d was not found".formatted(id)));
    }
}
