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

import static org.mockito.ArgumentMatchers.any;
   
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
		when(userRepository.findByEmail("user1@example.com")).thenReturn(Optional.of(user));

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

		when(taskRepository.findAllByUserId(1L)).thenReturn(List.of(task1, task2));

		List<TaskResponseDTO> result = taskService.getAllTasks("user1@example.com");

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

		when(userRepository.findByEmail("user1@example.com")).thenReturn(Optional.of(user));

		when(taskRepository.findAllByUserId(1L)).thenReturn(List.of());

		List<TaskResponseDTO> result = taskService.getAllTasks("user1@example.com");

		assertEquals(0, result.size());
	}

	@Test
	void createTask_shouldCreateTaskForAuthenticatedUser() {

		User user = new User();
		user.setId(1L);
		user.setEmail("user1@example.com");

		when(userRepository.findByEmail("user1@example.com")).thenReturn(Optional.of(user));

		Task task = new Task();
		task.setTitle("Learn Mockito");
		task.setDescription("Practice unit testing");
		task.setStatus(Status.IN_PROGRESS);
		task.setPriority(Priority.HIGH);
		task.setDueDate(LocalDate.of(2026, 12, 10));

		when(taskRepository.save(task)).thenReturn(task);

		TaskResponseDTO result = taskService.createTask(task, "user1@example.com");

		assertEquals("Learn Mockito", result.getTitle());
		assertEquals("Practice unit testing", result.getDescription());
		assertEquals(Status.IN_PROGRESS, result.getStatus());
		assertEquals(Priority.HIGH, result.getPriority());
		assertEquals(user, task.getUser());    
		verify(userRepository).findByEmail("user1@example.com");
		verify(taskRepository).save(task);
	}

	@Test
	void getTaskById_shouldReturnTaskForAuthenticatedUser() {

		User user = new User();
		user.setId(1L);
		user.setEmail("user1@example.com");

		when(userRepository.findByEmail("user1@example.com")).thenReturn(Optional.of(user));

		Task task = new Task();
		task.setId(101L);
		task.setTitle("Learn JUnit");     
		task.setDescription("Practice Mockito tests");
		task.setStatus(Status.TODO);
		task.setPriority(Priority.MEDIUM);
		task.setDueDate(LocalDate.of(2026, 12, 15));
		task.setUser(user);

		when(taskRepository.findByIdAndUserId(101L, 1L)).thenReturn(Optional.of(task));

		TaskResponseDTO result = taskService.getTaskById(101L, "user1@example.com");

		assertEquals(101L, result.getId());
		assertEquals("Learn JUnit", result.getTitle());
		assertEquals("Practice Mockito tests", result.getDescription());
		assertEquals(Status.TODO, result.getStatus());
		assertEquals(Priority.MEDIUM, result.getPriority());

		verify(userRepository).findByEmail("user1@example.com");
		verify(taskRepository).findByIdAndUserId(101L, 1L);
	}
	
	@Test

	void getTaskById_shouldReturnTask_whenTaskBelongsToUser() {

	    User user = new User();

	    user.setId(1L);

	    Task task = new Task();

	    task.setId(101L);

	    task.setTitle("Prepare Java Interview");

	    task.setDescription("Revise Core Java");

	    when(userRepository.findByEmail("test@gmail.com"))

	            .thenReturn(Optional.of(user));

	    when(taskRepository.findByIdAndUserId(101L, 1L))

	            .thenReturn(Optional.of(task));

	    TaskResponseDTO response =

	            taskService.getTaskById(101L, "test@gmail.com");

	    assertEquals(101L, response.getId());

	    assertEquals("Prepare Java Interview", response.getTitle());

	    verify(taskRepository).findByIdAndUserId(101L, 1L);

	}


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