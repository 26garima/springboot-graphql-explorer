package com.example.projecttracker.repository;

import com.example.projecttracker.domain.Project;
import com.example.projecttracker.domain.ProjectStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByStatus(ProjectStatus status);
}
