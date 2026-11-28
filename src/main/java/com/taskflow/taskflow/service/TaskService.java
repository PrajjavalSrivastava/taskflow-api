package com.taskflow.taskflow.service;

import com.taskflow.taskflow.entity.Task;
import com.taskflow.taskflow.entity.User;
import com.taskflow.taskflow.exception.TaskNotFoundException;
import com.taskflow.taskflow.repository.TaskRepository;
import com.taskflow.taskflow.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

import com.taskflow.taskflow.dto.TaskResponseDTO;

@Service
public class TaskService {

	private final TaskRepository taskRepository;
	private final UserRepository userRepository;

	public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
		this.taskRepository = taskRepository;
		this.userRepository = userRepository;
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

	// Find the authenticated user using JWT subject (email)
	private User getUserByEmail(String email) {
		return userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
	}

	// Create a task for the authenticated user
	public TaskResponseDTO createTask(Task task, String email) {

		User user = getUserByEmail(email);
		task.setUser(user);

		Task savedTask = taskRepository.save(task);

		return convertToDTO(savedTask);
	}

	// Fetch only the authenticated user's tasks
	public List<TaskResponseDTO> getAllTasks(String email) {

		User user = getUserByEmail(email);

		return taskRepository.findAllByUserId(user.getId()).stream().map(this::convertToDTO).toList();
	}

	// Internal method: fetch task only if it belongs to the authenticated user
	private Task findTaskById(Long id, String email) {

		User user = getUserByEmail(email);

		return taskRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + id));
	}

	// Fetch a task and return its response DTO
	public TaskResponseDTO getTaskById(Long id, String email) {

		Task task = findTaskById(id, email);

		return convertToDTO(task);
	}

	// Update only the authenticated user's task
	public TaskResponseDTO updateTask(Long id, Task updatedTask, String email) {

		Task task = findTaskById(id, email);

		task.setTitle(updatedTask.getTitle());
		task.setDescription(updatedTask.getDescription());
		task.setStatus(updatedTask.getStatus());
		task.setPriority(updatedTask.getPriority());
		task.setDueDate(updatedTask.getDueDate());

		Task updated = taskRepository.save(task);

		return convertToDTO(updated);
	}

	// Delete only the authenticated user's task
	public void deleteTask(Long id, String email) {

		Task task = findTaskById(id, email);

		taskRepository.delete(task);
	}
}
