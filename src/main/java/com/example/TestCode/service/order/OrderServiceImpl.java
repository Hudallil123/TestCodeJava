package com.example.TestCode.service.order;

import com.example.TestCode.constant.MessageConstants;
import com.example.TestCode.dto.order.OrderRequest;
import com.example.TestCode.dto.order.OrderResponse;
import com.example.TestCode.dto.order.PaymentRequest;
import com.example.TestCode.dto.order.PaymentResponse;
import com.example.TestCode.entity.Order;
import com.example.TestCode.entity.Product;
import com.example.TestCode.exception.PaymentRejectedException;
import com.example.TestCode.exception.PaymentServiceUnavailableException;
import com.example.TestCode.mapper.OrderMapper;
import com.example.TestCode.repository.OrderRepository;
import com.example.TestCode.repository.ProductRepository;
import com.example.TestCode.service.PaymentService;
import com.example.TestCode.service.PaymentWorker;
import com.example.TestCode.service.user.UserOrderProjection;
import com.example.TestCode.util.EntityFinder;
import com.example.TestCode.util.PageUtil;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutorService;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderMapper mapper;
    private final OrderPersistenceService orderPersistenceService;
    private final PaymentService paymentService;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderPaymentService orderPaymentService;
    private final ThreadPoolTaskExecutor orderPaymentExecutor;
    private final PaymentWorker paymentWorker;

    @Override
    public OrderResponse createV2(OrderRequest request) {

        log.info(
                "Creating order. userId={}, productId={}, quantity={}, thread={}",
                request.getUserId(),
                request.getProductId(),
                request.getQuantity(),
                Thread.currentThread().getName()
        );

        // Create order + reserve stock
        Order order = orderPersistenceService.createOrderV2(request);

        log.info(
                "Order created. orderId={}, status={}, thread={}",
                order.getId(),
                order.getStatus(),
                Thread.currentThread().getName()
        );

        // Create payment request
        PaymentRequest paymentRequest =
                PaymentRequest.builder()
                        .orderId(order.getId())
                        .amount(order.getTotalPrice())
                        .idempotencyKey(
                                "ORDER-" + order.getId()
                        )
                        .build();

        // Submit payment to worker thread
        orderPaymentExecutor.execute(
                () -> paymentWorker.process(paymentRequest)
        );

        log.info(
                "Payment task submitted. orderId={}, thread={}",
                order.getId(),
                Thread.currentThread().getName()
        );

        // 5. Return immediately with PENDING
//        Order pendingOrder = orderPaymentService.getOrder(order.getId());
        return mapper.toResponse(order);
    }

    @Override
    public OrderResponse create(OrderRequest request) {

        log.info(
                "Creating order. userId={}, productId={}, quantity={}",
                request.getUserId(),
                request.getProductId(),
                request.getQuantity()
        );

        Order order = orderPersistenceService.createOrder(request);

        log.info(
                "Order created. orderId={}, status={}",
                order.getId(),
                order.getStatus()
        );

        PaymentRequest paymentRequest =
                PaymentRequest.builder()
                        .orderId(order.getId())
                        .amount(order.getTotalPrice())
                        .idempotencyKey(
                                "ORDER-" + order.getId()
                        )
                        .build();

        try {

            PaymentResponse paymentResponse = paymentService.processPayment(paymentRequest);
            orderPaymentService.handlePaymentSuccess(
                    order.getId(),
                    paymentResponse
            );

        } catch (PaymentServiceUnavailableException ex) {

            log.warn("Payment service unavailable. orderId={}", order.getId());

        } catch (PaymentRejectedException ex) {

            log.warn(
                    "Payment rejected. orderId={}, reason={}",
                    order.getId(),
                    ex.getMessage()
            );

            orderPaymentService.handlePaymentFailed(order.getId());
        }

        Order updatedOrder = orderPaymentService.getOrder(order.getId());

        return mapper.toResponse(updatedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {

        log.info("Get order by id={}", id);

        Order order = EntityFinder.findById(
                orderRepository,
                id,
                MessageConstants.ORDER_NOT_FOUND
        );

        return mapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> findAll(int page, int size) {

        log.info("Get all orders page={} size={}", page, size);

        Pageable pageable = PageUtil.pageable(
                page,
                size
        );

        return orderRepository.findAll(pageable)
                .map(mapper::toResponse);
    }

    /** FETCH JOIN **/
    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> findAllFetchJoin() {
        return orderRepository
                .findAllWithUserAndProduct()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    /** FETCH JOIN Pagination **/
    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> findAllFetchJoinCustome(int page, int size) {
        Pageable pageable = PageUtil.pageable(
                page,
                size
        );
        return orderRepository.findAllWithUserAndProduct(pageable)
                .map(mapper::toResponse);
    }

    @Override
    public void delete(Long id) {
        log.info("Delete order id={}", id);
        Order order = EntityFinder.findById(
                orderRepository,
                id,
                MessageConstants.ORDER_NOT_FOUND
        );
        Product product = order.getProduct();
        product.setStock(product.getStock() + order.getQuantity());

        productRepository.save(product);
        orderRepository.delete(order);

        log.info("Order deleted successfully. Stock restored.");
    }

    @Override
    public OrderResponse update(Long id, OrderRequest request) {
        throw new UnsupportedOperationException(
                "Update order is not supported."
        );
    }

    @Override
    public List<UserOrderProjection> dashboard() {
        return orderRepository.dashboard();
    }

}
