package com.example.TestCode.service;

import com.example.TestCode.client.PaymentClient;
import com.example.TestCode.dto.PaymentRequest;
import com.example.TestCode.dto.PaymentResponse;
import com.example.TestCode.exception.PaymentRejectedException;
import com.example.TestCode.exception.PaymentServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentClient paymentClient;

    @CircuitBreaker(
            name = "payment",
            fallbackMethod = "paymentFallback"
    )
    @Retry(name = "payment")
    public PaymentResponse processPayment(
            PaymentRequest request
    ) {

        log.info(
                "Processing payment. orderId={}, amount={}",
                request.getOrderId(),
                request.getAmount()
        );

        return paymentClient.pay(request);
    }

    private PaymentResponse paymentFallback(
            PaymentRequest request,
            Throwable throwable
    ) {

        log.error(
                "Payment service unavailable. orderId={}, reason={}",
                request.getOrderId(),
                throwable.getMessage(),
                throwable
        );

        throw new PaymentServiceUnavailableException(
                "Payment service unavailable after retry",
                throwable
        );
    }
}
