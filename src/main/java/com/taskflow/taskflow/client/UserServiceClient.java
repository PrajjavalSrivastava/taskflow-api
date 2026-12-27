package com.taskflow.taskflow.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Component
public class UserServiceClient {

    @Value("${demo.user-service.fail:false}")
    private boolean simulateFailure;

    @CircuitBreaker(
        name = "userService",
        fallbackMethod = "getUserFallback"
    )
    public String getUser(Long userId) {

        System.out.println("Calling User Service...");

        // Simulate User Service failure
        if (simulateFailure) {
            throw new RuntimeException(
                "User Service is unavailable"
            );
        }

        return "User details for ID: " + userId;
    }

    public String getUserFallback(
            Long userId,
            Throwable exception) {

        System.out.println(
            "Circuit Breaker fallback executed: "
            + exception.getMessage()
        );

        throw new IllegalStateException(
            "User Service is unavailable. "
            + "Task creation cannot continue.",
            exception
        );
    }
}
