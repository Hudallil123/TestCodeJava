package com.example.TestCode.repository;

import com.example.TestCode.constant.OrderStatus;
import com.example.TestCode.dto.user.UserOrderSummary;
import com.example.TestCode.entity.Order;
import com.example.TestCode.service.user.UserOrderProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query(value="""
    SELECT
    u.name as name,
    COUNT(*) as totalOrder
    FROM users u
    JOIN orders o
    ON o.user_id=u.id
    GROUP BY u.name
    """, nativeQuery=true)
    List<UserOrderProjection> dashboard();

    // FETCH
    @Query("""
            SELECT o
            FROM Order o
            JOIN FETCH o.user
            JOIN FETCH o.product
            """)
    List<Order> findAllWithUserAndProduct();

    // FETCH PAGE
    @Query("""
            SELECT o
            FROM Order o
            JOIN FETCH o.user
            JOIN FETCH o.product
            """)
    Page<Order> findAllWithUserAndProduct(Pageable pageable);
    Optional<Order> findByIdAndStatus(
            Long id,
            OrderStatus status
    );

//    @Query("""
//    SELECT new com.example.TestCode.dto.user.UserOrderSummary(
//        u.name,
//        COUNT(o.id)
//    )
//    FROM User u
//    JOIN u.orders o
//    GROUP BY u.name
//    HAVING COUNT(o.id) > :minimumOrder
//""")
//    List<UserOrderSummary> findUserOrderSummary(
//            @Param("minimumOrder")
//            Long minimumOrder
//    );
}