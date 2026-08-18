package com.example.TestCode.controller;

import com.example.TestCode.constant.MessageConstants;
import com.example.TestCode.dto.ApiResponse;
import com.example.TestCode.dto.order.OrderRequest;
import com.example.TestCode.dto.order.OrderResponse;
import com.example.TestCode.service.order.OrderService;
import com.example.TestCode.util.ApiResponseUtil;
import com.example.TestCode.util.PageUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {


    private final OrderService service;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> create(
            @Valid @RequestBody OrderRequest request) {

        return ApiResponseUtil.created(
                service.create(request),
                MessageConstants.ORDER_CREATED
        );

    }

    @PostMapping("/v2")
    public ResponseEntity<ApiResponse<OrderResponse>> createV2(
            @RequestBody OrderRequest request
    ) {

        OrderResponse response = service.createV2(request);

        return ApiResponseUtil.success(
                response,
                MessageConstants.ORDER_CREATED
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> findAll(

            @RequestParam(defaultValue = "1")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        Page<OrderResponse> result = service.findAll(page, size);

        return ApiResponseUtil.successPage(
                result.getContent(),
                PageUtil.from(result),
                MessageConstants.ORDERS_FOUND
        );

    }
}
