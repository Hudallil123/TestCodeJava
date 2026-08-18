package com.example.TestCode.service.order;

import com.example.TestCode.constant.MessageConstants;
import com.example.TestCode.constant.OrderStatus;
import com.example.TestCode.dto.order.OrderRequest;
import com.example.TestCode.entity.Order;
import com.example.TestCode.entity.Product;
import com.example.TestCode.entity.User;
import com.example.TestCode.exception.ResourceNotFoundException;
import com.example.TestCode.repository.OrderRepository;
import com.example.TestCode.repository.ProductRepository;
import com.example.TestCode.repository.UserRepository;
import com.example.TestCode.util.EntityFinder;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderPersistenceService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public Order createOrderV2(OrderRequest request) {

        Product product =
                productRepository.findById(request.getProductId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        int updated =
                productRepository.decreaseStock(
                        product.getId(),
                        request.getQuantity()
                );

        if (updated == 0) {
            throw new IllegalStateException("Insufficient stock");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = new Order();

        order.setUser(user);
        order.setProduct(product);
        order.setQuantity(request.getQuantity());

        order.setTotalPrice(
                product.getPrice()
                        .multiply(
                                BigDecimal.valueOf(
                                        request.getQuantity()
                                )
                        )
        );

        order.setStatus(OrderStatus.PENDING);
        return orderRepository.save(order);
    }

    @Transactional
    public Order createOrder(OrderRequest request) {

        User user = EntityFinder.findById(
                userRepository,
                request.getUserId(),
                MessageConstants.USER_NOT_FOUND
        );

        Product product = EntityFinder.findById(
                productRepository,
                request.getProductId(),
                MessageConstants.PRODUCT_NOT_FOUND
        );

        validateQuantity(request.getQuantity());

        int updatedRows =
                productRepository.decreaseStock(
                        request.getProductId(),
                        request.getQuantity()
                );

        if (updatedRows == 0) {
            throw new IllegalArgumentException(
                    MessageConstants.INSUFFICIENT_STOCK
            );
        }

        BigDecimal totalPrice =
                product.getPrice()
                        .multiply(
                                BigDecimal.valueOf(
                                        request.getQuantity()
                                )
                        );

        Order order = Order.builder()
                .user(user)
                .product(product)
                .quantity(request.getQuantity())
                .totalPrice(totalPrice)
                .status(OrderStatus.PENDING_PAYMENT)
                .build();

        return orderRepository.save(order);
    }

    private void validateQuantity(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }
        log.info(
                "Quantity validated. quantity={}",
                quantity
        );
    }
}
