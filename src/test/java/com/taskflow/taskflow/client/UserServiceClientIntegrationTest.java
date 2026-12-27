package com.taskflow.taskflow.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

@SpringBootTest(properties = {
		"TASKFLOW_JWT_SECRET=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
	    "demo.user-service.fail=false",
	    "resilience4j.circuitbreaker.instances.userService.slidingWindowSize=5",
	    "resilience4j.circuitbreaker.instances.userService.minimumNumberOfCalls=5",
	    "resilience4j.circuitbreaker.instances.userService.failureRateThreshold=50",
	    "resilience4j.circuitbreaker.instances.userService.waitDurationInOpenState=10s"
	})
class UserServiceClientIntegrationTest {

    @Autowired
    private UserServiceClient userServiceClient;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Test
    void springCircuitBreaker_shouldInterceptCallsAndOpenAfterFailures() {

        CircuitBreaker circuitBreaker =
                circuitBreakerRegistry.circuitBreaker("userService");

        // Verify Spring-managed bean and initial state
        assertNotNull(userServiceClient);

        assertEquals(
                CircuitBreaker.State.CLOSED,
                circuitBreaker.getState()
        );

        // Simulate User Service failure
        ReflectionTestUtils.setField(
                userServiceClient,
                "simulateFailure",
                true
        );

        // Send five failing calls
        for (int i = 0; i < 5; i++) {

            assertThrows(
                    IllegalStateException.class,
                    () -> userServiceClient.getUser(101L)
            );
        }

        // Verify that the actual Spring Circuit Breaker opened
        assertEquals(
                CircuitBreaker.State.OPEN,
                circuitBreaker.getState()
        );
    }
}
