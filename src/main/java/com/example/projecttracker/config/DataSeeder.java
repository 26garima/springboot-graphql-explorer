package com.example.projecttracker.config;

import com.example.projecttracker.domain.Priority;
import com.example.projecttracker.domain.Project;
import com.example.projecttracker.domain.ProjectStatus;
import com.example.projecttracker.domain.Role;
import com.example.projecttracker.domain.Task;
import com.example.projecttracker.domain.TaskStatus;
import com.example.projecttracker.domain.User;
import com.example.projecttracker.repository.ProjectRepository;
import com.example.projecttracker.repository.TaskRepository;
import com.example.projecttracker.repository.UserRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedProjectTrackerData(ProjectRepository projectRepository, TaskRepository taskRepository, UserRepository userRepository) {
        return args -> {
            User maya = userRepository.save(new User("Maya Rao", "maya@example.com", Role.MANAGER));
            User leo = userRepository.save(new User("Leo Chen", "leo@example.com", Role.ENGINEER));
            User priya = userRepository.save(new User("Priya Shah", "priya@example.com", Role.QA));
            User noah = userRepository.save(new User("Noah Kim", "noah@example.com", Role.DESIGNER));

            Project launch = projectRepository.save(new Project("Mobile Launch", "Ship the first mobile app release.", ProjectStatus.ACTIVE));
            Project analytics = projectRepository.save(new Project("Analytics Refresh", "Improve reporting dashboards and event tracking.", ProjectStatus.PLANNED));
            Project cleanup = projectRepository.save(new Project("Legacy Cleanup", "Retire old workflows after migration.", ProjectStatus.COMPLETED));

            taskRepository.save(new Task("Design onboarding screens", "Create the first-run experience for new users.", TaskStatus.IN_PROGRESS, Priority.HIGH, LocalDate.now().plusDays(5), launch, noah));
            taskRepository.save(new Task("Implement push notifications", "Wire notification settings and delivery events.", TaskStatus.TODO, Priority.HIGH, LocalDate.now().plusDays(12), launch, leo));
            taskRepository.save(new Task("Run app store regression", "Validate the release candidate across supported devices.", TaskStatus.BLOCKED, Priority.MEDIUM, LocalDate.now().plusDays(16), launch, priya));
            taskRepository.save(new Task("Define KPI events", "Agree on the events needed for launch reporting.", TaskStatus.TODO, Priority.MEDIUM, LocalDate.now().plusDays(7), analytics, maya));
            taskRepository.save(new Task("Archive old batch job", "Disable the nightly process after final data checks.", TaskStatus.DONE, Priority.LOW, LocalDate.now().minusDays(3), cleanup, leo));
        };
    }
}
