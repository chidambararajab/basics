package com.project.basics.service;

import com.project.basics.dto.TaskPatchRequest;
import com.project.basics.dto.TaskRequest;
import com.project.basics.dto.TaskResponse;
import com.project.basics.entity.Task;
import com.project.basics.exception.ResourceNotFoundException;
import com.project.basics.mapper.TaskMapper;
import com.project.basics.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    public TaskResponse create(TaskRequest request, Long userId) {
        Task task = taskMapper.toEntity(request, userId);
        Task saved = taskRepository.save(task);
        return taskMapper.toResponse(saved);
    }

    public List<TaskResponse> getAll(Long userId) {
        return taskRepository.findByUserId(userId)
                .stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    public TaskResponse getById(Long taskId, Long userId) {
        Task task = findTaskByIdAndUser(taskId, userId);
        return taskMapper.toResponse(task);
    }

    public TaskResponse update(Long taskId, TaskRequest request, Long userId) {
        Task task = findTaskByIdAndUser(taskId, userId);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        Task updated = taskRepository.save(task);
        return taskMapper.toResponse(updated);
    }

    public TaskResponse patch(Long taskId, TaskPatchRequest request, Long userId) {
        Task task = findTaskByIdAndUser(taskId, userId);

        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }

        Task updated = taskRepository.save(task);
        return taskMapper.toResponse(updated);
    }

    public void delete(Long taskId, Long userId) {
        Task task = findTaskByIdAndUser(taskId, userId);
        taskRepository.delete(task);
    }

    // ── Private helpers ─────────────────────────────────────────────────────

    private Task findTaskByIdAndUser(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));

        if (!task.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Task", taskId); // don't expose other users' tasks
        }
        return task;
    }
}
