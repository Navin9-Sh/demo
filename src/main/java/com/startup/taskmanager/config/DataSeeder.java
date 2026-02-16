package com.startup.taskmanager.config;

import com.startup.taskmanager.entity.Role;
import com.startup.taskmanager.entity.Task;
import com.startup.taskmanager.entity.TaskStatus;
import com.startup.taskmanager.entity.User;
import com.startup.taskmanager.repository.TaskRepository;
import com.startup.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = userRepository.save(User.builder()
                .fullName("Admin User")
                .email("admin@taskflow.dev")
                .password(passwordEncoder.encode("Admin@123"))
                .role(Role.ROLE_ADMIN)
                .active(true)
                .build());

        User user = userRepository.save(User.builder()
                .fullName("Riya Sharma")
                .email("riya@taskflow.dev")
                .password(passwordEncoder.encode("User@1234"))
                .role(Role.ROLE_USER)
                .active(true)
                .build());

        taskRepository.save(Task.builder()
                .title("Prepare onboarding checklist")
                .description("Create a one-pager onboarding checklist for new interns.")
                .category("Operations")
                .status(TaskStatus.IN_PROGRESS)
                .dueDate(LocalDateTime.now().plusDays(3))
                .owner(user)
                .build());

        taskRepository.save(Task.builder()
                .title("Review API response format")
                .description("Make sure API error responses are consistent for frontend use.")
                .category("Engineering")
                .status(TaskStatus.TODO)
                .dueDate(LocalDateTime.now().plusDays(7))
                .owner(admin)
                .build());
    }
}
