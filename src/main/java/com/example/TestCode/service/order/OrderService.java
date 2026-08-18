package com.example.TestCode.service.order;

import com.example.TestCode.dto.OrderRequest;
import com.example.TestCode.dto.OrderResponse;
import com.example.TestCode.service.user.UserOrderProjection;
import org.springframework.data.domain.Page;

import java.util.List;

public interface OrderService {

    OrderResponse create(OrderRequest request);

    OrderResponse findById(Long id);

    Page<OrderResponse> findAll(int page, int size);

    List<OrderResponse> findAllFetchJoin();

    Page<OrderResponse> findAllFetchJoinCustome(int page, int size);

    void delete (Long id);

    OrderResponse update (Long id, OrderRequest request);

    List<UserOrderProjection> dashboard ();

}


