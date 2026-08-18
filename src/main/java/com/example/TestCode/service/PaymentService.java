package com.example.TestCode.service;

import com.example.TestCode.client.PaymentClient;
import com.example.TestCode.dto.order.PaymentRequest;
import com.example.TestCode.dto.order.PaymentResponse;
import com.example.TestCode.exception.PaymentServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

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
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info(
                "Processing payment. orderId={}, amount={}",
                request.getOrderId(),
                request.getAmount()
        );

//        try {
//            Thread.sleep(5000);
//        } catch (InterruptedException ex) {
//            Thread.currentThread().interrupt();
//            throw new RuntimeException("Payment interrupted", ex);
//        }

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
