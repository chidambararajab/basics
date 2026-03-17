package com.project.basics.mapper;

import com.project.basics.dto.TaskRequest;
import com.project.basics.dto.TaskResponse;
import com.project.basics.entity.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public Task toEntity(TaskRequest request, Long userId) {
        return new Task(
                request.getTitle(),
                request.getDescription(),
                request.getStatus(),
                userId
        );
    }

    public TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCreatedAt(),
                task.getUserId()
        );
    }
}
