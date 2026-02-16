package com.startup.taskmanager.controller;

import com.startup.taskmanager.dto.task.TaskRequest;
import com.startup.taskmanager.dto.task.TaskResponse;
import com.startup.taskmanager.entity.TaskStatus;
import com.startup.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TaskResponse> create(
            Authentication authentication,
            @Valid @RequestPart("task") TaskRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        return ResponseEntity.ok(taskService.createTask(authentication.getName(), request, file));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TaskResponse> update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestPart("task") TaskRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        return ResponseEntity.ok(taskService.updateTask(authentication.getName(), id, request, file));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication authentication, @PathVariable Long id) {
        taskService.deleteTask(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> get(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(authentication.getName(), id));
    }

    @GetMapping
    public ResponseEntity<Page<TaskResponse>> listMine(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) String q
    ) {
        return ResponseEntity.ok(taskService.listMyTasks(authentication.getName(), page, size, status, q));
    }
}
