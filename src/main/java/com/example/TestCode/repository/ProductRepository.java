package com.example.TestCode.repository;

import com.example.TestCode.dto.product.ProductDashboard;
import com.example.TestCode.dto.product.ProductStockStatus;
import com.example.TestCode.entity.Order;
import com.example.TestCode.entity.Product;
import com.example.TestCode.service.product.ProductSummary;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository
        extends JpaRepository<Product,Long>,
        JpaSpecificationExecutor<Product>, ProductRepositoryCustom {

    boolean existsByNameIgnoreCase(String name);

    Optional<Product> findByNameIgnoreCase(String name);

    Page<Product> findByNameContainingIgnoreCase(
            String keyword,
            Pageable pageable);

    // ATOMIC UPDATE RACE CONDITION
    @Modifying
    @Query("""
        UPDATE Product p
        SET p.stock = p.stock - :quantity
        WHERE p.id = :productId
          AND p.stock >= :quantity
    """)
    int decreaseStock(
            @Param("productId")
            Long productId,

            @Param("quantity")
            int quantity
    );

    // ===== JPQL =====

    @Query(value="""
SELECT *
FROM products
WHERE LOWER(name)
LIKE LOWER(CONCAT('%',:keyword,'%'))
""", nativeQuery=true)
    List<Product> search(
            @Param("keyword")
            String keyword);

    @Query("""
       SELECT p
       FROM Product p
       WHERE LOWER(p.name)
       LIKE LOWER(CONCAT('%',:keyword,'%'))
       """)
    Page<Product> search(
            @Param("keyword")
            String keyword,
            Pageable pageable);

    @Query("""
SELECT COUNT(p)
FROM Product p
""")
    Long countProduct();

    @Query("""
    SELECT MIN(p.price)
    FROM Product p
""")
    BigDecimal minimumPrice();

    @Query("""
SELECT SUM(p.stock)
FROM Product p
""")
    Long totalStock();

    @Query("""
SELECT AVG(p.price)
FROM Product p
""")
    Double averagePrice();

    @Query("""
SELECT o
FROM Order o
JOIN o.user u
WHERE u.name = :name
""")
    List<Order> findOrderByUser(
            String name);

    @Query("""
SELECT o
FROM Order o
JOIN o.product p
WHERE p.stock > 0
""")
    List<Order> availableOrder();

    // Projection
    @Query("""
    SELECT
    p.id as id,
    p.name as name,
    p.price as price
    FROM Product p
""")
    List<ProductSummary> findSummary();

    // DTO Projection
    @Query("""
    SELECT new com.example.TestCode.dto.product.ProductDashboard(
        p.name,
        p.price
    )
    FROM Product p
""")
    List<ProductDashboard> dashboard();

    // Pessimistic Locking (Lock ROW DATA)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
SELECT p
FROM Product p
WHERE p.id=:id
""")
    Optional<Product> findByIdForUpdate(Long id);

    @Query("""
    SELECT new com.example.TestCode.dto.product.ProductStockStatus(
        p.name,
        p.stock,
        CASE
            WHEN p.stock = 0 THEN 'OUT_OF_STOCK'
            WHEN p.stock <= 10 THEN 'LOW_STOCK'
            ELSE 'AVAILABLE'
        END
    )
    FROM Product p
""")
    List<ProductStockStatus> findProductStockStatus();
}