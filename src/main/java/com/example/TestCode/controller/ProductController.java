package com.example.TestCode.controller;

import com.example.TestCode.constant.MessageConstants;
import com.example.TestCode.dto.ApiResponse;
import com.example.TestCode.dto.product.ProductFilter;
import com.example.TestCode.dto.product.ProductRequest;
import com.example.TestCode.dto.product.ProductResponse;
import com.example.TestCode.service.product.ProductService;
import com.example.TestCode.service.product.ProductSummary;
import com.example.TestCode.util.ApiResponseUtil;
import com.example.TestCode.util.PageUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAll(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "id")
            String sortBy,

            @RequestParam(defaultValue = "ASC")
            Sort.Direction direction) {

        Page<ProductResponse> result = service.findAll(
                page,
                size,
                sortBy,
                direction
        );

        return ApiResponseUtil.successPage(
                result.getContent(),
                PageUtil.from(result),
                MessageConstants.PRODUCTS_FOUND
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getById(
            @PathVariable Long id) {

        return ApiResponseUtil.success(
                service.findById(id),
                MessageConstants.PRODUCT_FOUND
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(
            @Valid @RequestBody ProductRequest request) {
        return ApiResponseUtil.created(
                service.create(request),
                MessageConstants.PRODUCT_CREATED
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> search(

            ProductFilter filter,

            @RequestParam(defaultValue = "1")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "id")
            String sortBy,

            @RequestParam(defaultValue = "ASC")
            Sort.Direction direction) {

        Page<ProductResponse> result = service.search(
                filter,
                page,
                size,
                sortBy,
                direction
        );

        return ApiResponseUtil.successPage(
                result.getContent(),
                PageUtil.from(result),
                MessageConstants.PRODUCTS_FOUND
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        return ApiResponseUtil.success(
                service.update(id, request),
                MessageConstants.PRODUCT_UPDATED
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id) {

        service.delete(id);

        return ApiResponseUtil.success(
                null,
                MessageConstants.PRODUCT_DELETED
        );
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<List<ProductSummary>>> summary(){

        return ApiResponseUtil.success(
                service.summary(),
                MessageConstants.PRODUCTS_FOUND
        );
    }

}
