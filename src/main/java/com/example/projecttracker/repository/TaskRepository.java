package com.example.projecttracker.repository;

import com.example.projecttracker.domain.Task;
import com.example.projecttracker.domain.TaskStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectId(Long projectId);

    List<Task> findByStatus(TaskStatus status);

    List<Task> findByAssigneeId(Long assigneeId);

    List<Task> findByProjectIdAndStatus(Long projectId, TaskStatus status);

    List<Task> findByProjectIdAndAssigneeId(Long projectId, Long assigneeId);

    List<Task> findByStatusAndAssigneeId(TaskStatus status, Long assigneeId);

    List<Task> findByProjectIdAndStatusAndAssigneeId(Long projectId, TaskStatus status, Long assigneeId);
}
