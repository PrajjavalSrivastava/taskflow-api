package com.taskflow.taskflow.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;

class CircuitBreakerTest {

    @Test
    void circuitBreaker_shouldOpenAfterRepeatedFailures() {

        CircuitBreakerConfig config =
                CircuitBreakerConfig.custom()
                        .slidingWindowSize(5)
                        .minimumNumberOfCalls(5)
                        .failureRateThreshold(50)
                        .waitDurationInOpenState(Duration.ofSeconds(10))
                        .build();

        CircuitBreaker circuitBreaker =
                CircuitBreaker.of("testService", config);

        assertEquals(
                CircuitBreaker.State.CLOSED,
                circuitBreaker.getState()
        );

        for (int i = 0; i < 5; i++) {

            assertThrows(
                    RuntimeException.class,
                    () -> circuitBreaker.executeSupplier(() -> {
                        throw new RuntimeException("Service unavailable");
                    })
            );
        }

        assertEquals(
                CircuitBreaker.State.OPEN,
                circuitBreaker.getState()
        );

        assertThrows(
                CallNotPermittedException.class,
                () -> circuitBreaker.executeSupplier(() -> "Success")
        );
    }
    

@Test
void circuitBreaker_shouldRecoverAfterSuccessfulCalls() {

    CircuitBreakerConfig config =
            CircuitBreakerConfig.custom()
                    .slidingWindowSize(5)
                    .minimumNumberOfCalls(5)
                    .failureRateThreshold(50)
                    .waitDurationInOpenState(Duration.ofMillis(100))
                    .permittedNumberOfCallsInHalfOpenState(3)
                    .enableAutomaticTransitionFromOpenToHalfOpen()
                    .build();

    CircuitBreaker circuitBreaker =
            CircuitBreaker.of("recoveryTestService", config);

    // Generate five failures
    for (int i = 0; i < 5; i++) {

        assertThrows(
                RuntimeException.class,
                () -> circuitBreaker.executeSupplier(() -> {
                    throw new RuntimeException("Service unavailable");
                })
        );
    }

    // Verify OPEN state
    assertEquals(
            CircuitBreaker.State.OPEN,
            circuitBreaker.getState()
    );

    // Wait for OPEN state duration
    try {
        Thread.sleep(150);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException(e);
    }

    // First call triggers automatic transition to HALF_OPEN
    assertEquals(
            CircuitBreaker.State.HALF_OPEN,
            circuitBreaker.getState()
    );

    // Three successful recovery calls
    for (int i = 0; i < 3; i++) {

        String result = circuitBreaker.executeSupplier(
                () -> "Service recovered"
        );

        assertEquals("Service recovered", result);
    }

    // Verify CLOSED state
    assertEquals(
            CircuitBreaker.State.CLOSED,
            circuitBreaker.getState()
    );
}

}
