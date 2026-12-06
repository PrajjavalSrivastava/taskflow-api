package com.taskflow.taskflow.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class UserServiceClientTest {

    private UserServiceClient userServiceClient;

    @BeforeEach
    void setUp() {

        userServiceClient = new UserServiceClient();

        ReflectionTestUtils.setField(
                userServiceClient,
                "simulateFailure",
                false
        );
    }

    @Test
    void getUser_shouldReturnUserDetails_whenServiceAvailable() {

        String result = userServiceClient.getUser(101L);

        assertEquals("User details for ID: 101", result);
    }

    @Test
    void getUser_shouldThrowException_whenServiceUnavailable() {

        ReflectionTestUtils.setField(
                userServiceClient,
                "simulateFailure",
                true
        );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userServiceClient.getUser(101L)
        );

        assertEquals(
                "User Service is unavailable",
                exception.getMessage()
        );
    }
}
