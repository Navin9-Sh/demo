package com.startup.taskmanager.service;

import com.startup.taskmanager.dto.task.TaskRequest;
import com.startup.taskmanager.dto.task.TaskResponse;
import com.startup.taskmanager.entity.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

public interface TaskService {
    TaskResponse createTask(String email, TaskRequest request, MultipartFile attachment);
    TaskResponse updateTask(String email, Long taskId, TaskRequest request, MultipartFile attachment);
    void deleteTask(String email, Long taskId);
    TaskResponse getTaskById(String email, Long taskId);
    Page<TaskResponse> listMyTasks(String email, int page, int size, TaskStatus status, String query);
    Page<TaskResponse> listAllTasks(int page, int size, String query);
}
