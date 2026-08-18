package com.example.TestCode.service.order;

import com.example.TestCode.constant.OrderStatus;
import com.example.TestCode.dto.order.PaymentResponse;
import com.example.TestCode.entity.Order;
import com.example.TestCode.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderPaymentService {

    private final OrderRepository orderRepository;

    @Transactional
    public void handlePaymentSuccess(
            Long orderId,
            PaymentResponse paymentResponse
    ) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );

        if (order.getStatus() == OrderStatus.SUCCESS) {

            log.warn(
                    "Order already marked SUCCESS. orderId={}",
                    orderId
            );

            return;
        }

        order.setStatus(OrderStatus.SUCCESS);

        orderRepository.save(order);

        log.info(
                "Order payment successful. orderId={}, transactionId={}",
                orderId,
                paymentResponse.getTransactionId()
        );
    }

    @Transactional
    public void handlePaymentFailed(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );

        order.setStatus(OrderStatus.PAYMENT_FAILED);

        orderRepository.save(order);

        log.info(
                "Order payment failed. orderId={}",
                orderId
        );
    }

    @Transactional()
    public Order getOrder(Long orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );
    }
}
