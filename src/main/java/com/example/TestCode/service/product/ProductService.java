package com.example.TestCode.service.product;

import com.example.TestCode.dto.product.ProductFilter;
import com.example.TestCode.dto.product.ProductRequest;
import com.example.TestCode.dto.product.ProductResponse;
import com.example.TestCode.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface ProductService {

    ProductResponse create(ProductRequest request);

    ProductResponse update(Long id, ProductRequest request);

    ProductResponse findById(Long id);

    Page<ProductResponse> findAll(
            int page,
            int size,
            String sortBy,
            Sort.Direction direction
    );

    Page<ProductResponse> search(
            ProductFilter filter,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction
    );

    void delete(Long id);

    List<ProductSummary> summary();

    /** Automatis JOIN FETCH **/
    @EntityGraph(attributePaths = {
            "user",
            "product"
    })
    List<Order> findAll();
}
