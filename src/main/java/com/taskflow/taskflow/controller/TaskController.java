package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.dto.TaskRequestDTO;
import com.taskflow.taskflow.entity.Task;
import com.taskflow.taskflow.service.TaskService;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.taskflow.taskflow.dto.TaskResponseDTO;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public TaskResponseDTO createTask(
            @Valid @RequestBody TaskRequestDTO dto,
            @AuthenticationPrincipal Jwt jwt) {

        Task task = new Task();

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setPriority(dto.getPriority());
        task.setDueDate(dto.getDueDate());

        return taskService.createTask(task, jwt.getSubject());
    }

    @GetMapping
    public List<TaskResponseDTO> getAllTasks(
            @AuthenticationPrincipal Jwt jwt) {

        return taskService.getAllTasks(jwt.getSubject());
    }

    @GetMapping("/{id}")
    public TaskResponseDTO getTaskById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        return taskService.getTaskById(id, jwt.getSubject());
    }

    @PutMapping("/{id}")
    public TaskResponseDTO updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDTO dto,
            @AuthenticationPrincipal Jwt jwt) {

        Task task = new Task();

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setPriority(dto.getPriority());
        task.setDueDate(dto.getDueDate());

        return taskService.updateTask(id, task, jwt.getSubject());
    }

    @DeleteMapping("/{id}")
    public String deleteTask(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        taskService.deleteTask(id, jwt.getSubject());

        return "Task deleted successfully";
    }
}
