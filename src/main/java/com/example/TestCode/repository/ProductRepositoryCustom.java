package com.example.TestCode.repository;

import com.example.TestCode.dto.ProductFilter;
import com.example.TestCode.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductRepositoryCustom {

    Page<Product> search(
            ProductFilter filter,
            Pageable pageable
    );

}
