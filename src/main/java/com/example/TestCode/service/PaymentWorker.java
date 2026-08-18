package com.example.TestCode.service;

import com.example.TestCode.dto.order.PaymentRequest;
import com.example.TestCode.dto.order.PaymentResponse;
import com.example.TestCode.exception.PaymentRejectedException;
import com.example.TestCode.exception.PaymentServiceUnavailableException;
import com.example.TestCode.service.order.OrderPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentWorker {

    private final PaymentService paymentService;
    private final OrderPaymentService orderPaymentService;

    public void process(PaymentRequest paymentRequest) {

        Long orderId = paymentRequest.getOrderId();

        log.info(
                "Payment worker started. orderId={}, thread={}",
                orderId,
                Thread.currentThread().getName()
        );

        try {

            PaymentResponse paymentResponse = paymentService.processPayment(paymentRequest);
            orderPaymentService.handlePaymentSuccess(
                    orderId,
                    paymentResponse
            );

            log.info(
                    "Payment successful. orderId={}, thread={}",
                    orderId,
                    Thread.currentThread().getName()
            );

        } catch (PaymentRejectedException ex) {

            log.warn(
                    "Payment rejected. orderId={}, reason={}, thread={}",
                    orderId,
                    ex.getMessage(),
                    Thread.currentThread().getName()
            );

            orderPaymentService.handlePaymentFailed(orderId);

        } catch (PaymentServiceUnavailableException ex) {

            log.warn(
                    "Payment service unavailable. orderId={}, thread={}",
                    orderId,
                    Thread.currentThread().getName()
            );

        } catch (Exception ex) {

            log.error(
                    "Unexpected payment error. orderId={}, thread={}",
                    orderId,
                    Thread.currentThread().getName(),
                    ex
            );

            orderPaymentService.handlePaymentFailed(orderId);
        }
    }
}