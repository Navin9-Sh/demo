package com.startup.taskmanager.util;

import com.startup.taskmanager.dto.task.TaskResponse;
import com.startup.taskmanager.entity.Task;

public final class TaskMapper {

    private TaskMapper() {
    }

    public static TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .category(task.getCategory())
                .status(task.getStatus())
                .dueDate(task.getDueDate())
                .attachmentPath(task.getAttachmentPath())
                .ownerId(task.getOwner().getId())
                .ownerName(task.getOwner().getFullName())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
