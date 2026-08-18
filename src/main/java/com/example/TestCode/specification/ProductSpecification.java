package com.example.TestCode.specification;

import com.example.TestCode.dto.product.ProductFilter;
import com.example.TestCode.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecification {

    public static Specification<Product> filter(
            ProductFilter filter){

        return Specification
                .where(hasName(filter.getName()))
                .and(minPrice(filter.getMinPrice()))
                .and(maxPrice(filter.getMaxPrice()))
                .and(stock(filter.getStock()));
    }

    public static Specification<Product> hasName(String name){

        return (root, query, cb) -> {

            if(name == null || name.isBlank()){
                return null;
            }

            return cb.like(
                    cb.lower(root.get("name")),
                    "%" + name.toLowerCase() + "%"
            );
        };
    }

    public static Specification<Product> minPrice(
            BigDecimal price){

        return (root, query, cb) -> {
            if(price == null){
                return null;
            }
            return cb.greaterThanOrEqualTo(
                    root.get("price"),
                    price
            );
        };
    }

    public static Specification<Product> maxPrice(
            BigDecimal price){

        return (root, query, cb) -> {
            if(price == null){
                return null;
            }
            return cb.lessThanOrEqualTo(
                    root.get("price"),
                    price
            );
        };
    }

    public static Specification<Product> stock(
            Integer stock){

        return (root, query, cb) -> {
            if(stock == null){
                return null;
            }
            return cb.greaterThanOrEqualTo(
                    root.get("stock"),
                    stock
            );
        };
    }
}
