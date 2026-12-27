package com.taskflow.taskflow.service;

import com.taskflow.taskflow.client.UserServiceClient;
import com.taskflow.taskflow.entity.Task;
import com.taskflow.taskflow.entity.User;
import com.taskflow.taskflow.exception.TaskNotFoundException;
import com.taskflow.taskflow.repository.TaskRepository;
import com.taskflow.taskflow.repository.UserRepository;
import com.taskflow.taskflow.dto.TaskResponseDTO;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final UserServiceClient userServiceClient;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository,
            UserServiceClient userServiceClient) {

        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.userServiceClient = userServiceClient;
    }

    private TaskResponseDTO convertToDTO(Task task) {

        TaskResponseDTO dto = new TaskResponseDTO();

        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setDueDate(task.getDueDate());

        return dto;
    }

    // Find authenticated user using JWT subject (email)
    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));
    }

    // DEMO: Call simulated external User Service
    public String testUserServiceConnection(Long userId) {

        return userServiceClient.getUser(userId);
    }

    // Create task for authenticated user
    public TaskResponseDTO createTask(Task task, String email) {

        User user = getUserByEmail(email);
        task.setUser(user);

        Task savedTask = taskRepository.save(task);

        return convertToDTO(savedTask);
    }

    // Fetch only authenticated user's tasks
    public List<TaskResponseDTO> getAllTasks(String email) {

        User user = getUserByEmail(email);

        return taskRepository.findAllByUserId(user.getId())
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    private Task findTaskById(Long id, String email) {

        User user = getUserByEmail(email);

        return taskRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                    new TaskNotFoundException(
                        "Task not found with ID: " + id));
    }

    public TaskResponseDTO getTaskById(Long id, String email) {

        Task task = findTaskById(id, email);

        return convertToDTO(task);
    }

    public TaskResponseDTO updateTask(
            Long id, Task updatedTask, String email) {

        Task task = findTaskById(id, email);

        task.setTitle(updatedTask.getTitle());
        task.setDescription(updatedTask.getDescription());
        task.setStatus(updatedTask.getStatus());
        task.setPriority(updatedTask.getPriority());
        task.setDueDate(updatedTask.getDueDate());

        Task updated = taskRepository.save(task);

        return convertToDTO(updated);
    }

    public void deleteTask(Long id, String email) {

        Task task = findTaskById(id, email);

        taskRepository.delete(task);
    }
}
