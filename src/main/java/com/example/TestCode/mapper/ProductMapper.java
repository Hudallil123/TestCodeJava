package com.example.TestCode.mapper;

import com.example.TestCode.dto.product.ProductRequest;
import com.example.TestCode.dto.product.ProductResponse;
import com.example.TestCode.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequest request){

        return Product.builder()
                .name(request.getName())
                .price(request.getPrice())
                .stock(request.getStock())
                .build();

    }

    public ProductResponse toResponse(Product product){

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .stock(product.getStock())
                .build();

    }

    public void update(Product product,
                       ProductRequest request){

        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());

    }

}
