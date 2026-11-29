package com.taskflow.taskflow.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.taskflow.taskflow.repository.TaskRepository;
import com.taskflow.taskflow.repository.UserRepository;
import com.taskflow.taskflow.service.TaskService;

import java.util.Optional;

import com.taskflow.taskflow.entity.User;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import com.taskflow.taskflow.entity.Task;
import com.taskflow.taskflow.entity.Status;
import com.taskflow.taskflow.entity.Priority;

import static org.mockito.Mockito.verify;
import java.util.List;

import com.taskflow.taskflow.dto.TaskResponseDTO;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;
   
    @InjectMocks
    private TaskService taskService;

    @Test
    void getAllTasks_shouldReturnTasksForAuthenticatedUser() {
    	User user = new User();
    	user.setId(1L);
    	user.setEmail("user1@example.com");
    	when(userRepository.findByEmail("user1@example.com"))
        .thenReturn(Optional.of(user));
    	
    	Task task1 = new Task();

    	task1.setId(101L);
    	task1.setTitle("Learn Spring Boot");
    	task1.setDescription("Revise Spring Boot fundamentals");
    	task1.setStatus(Status.IN_PROGRESS);
    	task1.setPriority(Priority.HIGH);
    	task1.setDueDate(LocalDate.of(2026, 12, 5));
    	task1.setUser(user);
    	
    	Task task2 = new Task();

    	task2.setId(102L);
    	task2.setTitle("Practice JUnit");
    	task2.setDescription("Write unit tests using Mockito");
    	task2.setStatus(Status.TODO);
    	task2.setPriority(Priority.MEDIUM);
    	task2.setDueDate(LocalDate.of(2026, 12, 10));
    	task2.setUser(user);
    	
    	when(taskRepository.findAllByUserId(1L))
        .thenReturn(List.of(task1, task2));
    	
    	List<TaskResponseDTO> result =
    	        taskService.getAllTasks("user1@example.com");
    	
    	assertEquals(2, result.size());

    	assertEquals("Learn Spring Boot", result.get(0).getTitle());
    	assertEquals("Practice JUnit", result.get(1).getTitle());
    	
    	verify(taskRepository).findAllByUserId(1L);
    } 
    
    @Test
    void getAllTasks_shouldReturnEmptyListWhenUserHasNoTasks() {
    	User user = new User();

    	user.setId(1L);
    	user.setEmail("user1@example.com");

    	when(userRepository.findByEmail("user1@example.com"))
    	        .thenReturn(Optional.of(user));
    	
    	when(taskRepository.findAllByUserId(1L))
        .thenReturn(List.of());
    	
    	List<TaskResponseDTO> result =
    	        taskService.getAllTasks("user1@example.com");
    	
    	assertEquals(0, result.size());
    }
}