package com.example.TestCode.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class Resilience4jConfig {

    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RetryRegistry retryRegistry;

    @PostConstruct
    public void registerListeners() {

        registerPaymentCircuitBreaker();

        registerPaymentRetry();
    }

    private void registerPaymentCircuitBreaker() {

        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("payment");
        circuitBreaker.getEventPublisher()
                .onSuccess(event ->
                        log.info(
                                "[CIRCUIT-BREAKER] SUCCESS | name={} | duration={}ms",
                                event.getCircuitBreakerName(),
                                event.getElapsedDuration().toMillis()
                        )
                )

                .onError(event ->
                        log.error(
                                "[CIRCUIT-BREAKER] ERROR | name={} | duration={}ms | exception={} | message={}",
                                event.getCircuitBreakerName(),
                                event.getElapsedDuration().toMillis(),
                                event.getThrowable()
                                        .getClass()
                                        .getSimpleName(),
                                event.getThrowable().getMessage()
                        )
                )

                .onStateTransition(event ->
                        log.warn(
                                """
                                ==============================
                                [CIRCUIT-BREAKER] STATE CHANGE
                                Name       : {}
                                Transition : {}
                                ==============================
                                """,
                                event.getCircuitBreakerName(),
                                event.getStateTransition()
                        )
                )

                .onCallNotPermitted(event ->
                        log.warn(
                                "[CIRCUIT-BREAKER] CALL NOT PERMITTED | name={}",
                                event.getCircuitBreakerName()
                        )
                );
    }

    private void registerPaymentRetry() {

        Retry retry =
                retryRegistry.retry("payment");

        retry.getEventPublisher()

                .onRetry(event ->
                        log.warn(
                                "[PAYMENT-RETRY] " +
                                        "name={} | retryAttempt={} | exception={} | message={}",
                                event.getName(),
                                event.getNumberOfRetryAttempts(),
                                event.getLastThrowable()
                                        .getClass()
                                        .getSimpleName(),
                                event.getLastThrowable()
                                        .getMessage()
                        )
                )

                .onSuccess(event ->
                        log.info(
                                "[PAYMENT-RETRY] SUCCESS | name={} | attempts={}",
                                event.getName(),
                                event.getNumberOfRetryAttempts()
                        )
                )

                .onError(event ->
                        log.error(
                                "[PAYMENT-RETRY] FAILED | name={} | attempts={} | exception={}",
                                event.getName(),
                                event.getNumberOfRetryAttempts(),
                                event.getLastThrowable()
                                        .getClass()
                                        .getSimpleName()
                        )
                );
    }
}