package com.startup.taskmanager.service.impl;

import com.startup.taskmanager.dto.task.TaskRequest;
import com.startup.taskmanager.dto.task.TaskResponse;
import com.startup.taskmanager.entity.Task;
import com.startup.taskmanager.entity.TaskStatus;
import com.startup.taskmanager.entity.User;
import com.startup.taskmanager.exception.ResourceNotFoundException;
import com.startup.taskmanager.repository.TaskRepository;
import com.startup.taskmanager.repository.UserRepository;
import com.startup.taskmanager.service.TaskService;
import com.startup.taskmanager.util.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @Override
    public TaskResponse createTask(String email, TaskRequest request, MultipartFile attachment) {
        User owner = getUserByEmail(email);
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .status(request.getStatus())
                .dueDate(request.getDueDate())
                .attachmentPath(fileStorageService.store(attachment))
                .owner(owner)
                .build();
        return TaskMapper.toResponse(taskRepository.save(task));
    }

    @Override
    public TaskResponse updateTask(String email, Long taskId, TaskRequest request, MultipartFile attachment) {
        Task task = getOwnedTask(email, taskId);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setCategory(request.getCategory());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());
        if (attachment != null && !attachment.isEmpty()) {
            task.setAttachmentPath(fileStorageService.store(attachment));
        }
        return TaskMapper.toResponse(taskRepository.save(task));
    }

    @Override
    public void deleteTask(String email, Long taskId) {
        Task task = getOwnedTask(email, taskId);
        taskRepository.delete(task);
    }

    @Override
    public TaskResponse getTaskById(String email, Long taskId) {
        return TaskMapper.toResponse(getOwnedTask(email, taskId));
    }

    @Override
    public Page<TaskResponse> listMyTasks(String email, int page, int size, TaskStatus status, String query) {
        User owner = getUserByEmail(email);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Task> tasks;
        if (query != null && !query.isBlank()) {
            tasks = taskRepository.findByOwnerIdAndTitleContainingIgnoreCase(owner.getId(), query, pageable);
        } else if (status != null) {
            tasks = taskRepository.findByOwnerIdAndStatus(owner.getId(), status, pageable);
        } else {
            tasks = taskRepository.findByOwnerId(owner.getId(), pageable);
        }
        return tasks.map(TaskMapper::toResponse);
    }

    @Override
    public Page<TaskResponse> listAllTasks(int page, int size, String query) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Task> tasks = (query == null || query.isBlank())
                ? taskRepository.findAll(pageable)
                : taskRepository.findByTitleContainingIgnoreCase(query, pageable);
        return tasks.map(TaskMapper::toResponse);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Task getOwnedTask(String email, Long taskId) {
        User owner = getUserByEmail(email);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        if (!task.getOwner().getId().equals(owner.getId())) {
            throw new ResourceNotFoundException("Task not found for this user");
        }
        return task;
    }
}
