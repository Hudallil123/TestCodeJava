package com.example.TestCode.repository;

import com.example.TestCode.dto.product.ProductFilter;
import com.example.TestCode.entity.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.*;

import java.util.ArrayList;
import java.util.List;

public class ProductRepositoryImpl implements ProductRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Product> search(ProductFilter filter,
                                Pageable pageable) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);
        List<Predicate> predicates = new ArrayList<>();

        if (filter.getName() != null && !filter.getName().isBlank()) {
            predicates.add(
                    cb.like(
                            cb.lower(root.get("name")),
                            "%" + filter.getName().toLowerCase() + "%"
                    )
            );
        }

        if (filter.getMinPrice() != null) {
            predicates.add(
                    cb.greaterThanOrEqualTo(
                            root.get("price"),
                            filter.getMinPrice()
                    )
            );
        }

        if (filter.getMaxPrice() != null) {
            predicates.add(
                    cb.lessThanOrEqualTo(
                            root.get("price"),
                            filter.getMaxPrice()
                    )
            );
        }

        if (filter.getStock() != null) {

            predicates.add(
                    cb.greaterThanOrEqualTo(
                            root.get("stock"),
                            filter.getStock()
                    )
            );

        }

        cq.where(predicates.toArray(new Predicate[0]));
        if (pageable.getSort().isSorted()) {
            List<jakarta.persistence.criteria.Order> orders =
                    new ArrayList<>();

            pageable.getSort().forEach(order -> {
                if (order.isAscending()) {
                    orders.add(cb.asc(root.get(order.getProperty())));
                } else {
                    orders.add(cb.desc(root.get(order.getProperty())));
                }
            });
            cq.orderBy(orders);
        }

        TypedQuery<Product> query = entityManager.createQuery(cq);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<Product> products = query.getResultList();

        // COUNT QUERY
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Product> countRoot = countQuery.from(Product.class);
        List<Predicate> countPredicates = new ArrayList<>();

        if (filter.getName() != null && !filter.getName().isBlank()) {
            countPredicates.add(
                    cb.like(
                            cb.lower(countRoot.get("name")),
                            "%" + filter.getName().toLowerCase() + "%"
                    )
            );
        }

        if (filter.getMinPrice() != null) {
            countPredicates.add(
                    cb.greaterThanOrEqualTo(
                            countRoot.get("price"),
                            filter.getMinPrice()
                    )
            );
        }

        if (filter.getMaxPrice() != null) {
            countPredicates.add(
                    cb.lessThanOrEqualTo(
                            countRoot.get("price"),
                            filter.getMaxPrice()
                    )
            );
        }

        if (filter.getStock() != null) {
            countPredicates.add(
                    cb.greaterThanOrEqualTo(
                            countRoot.get("stock"),
                            filter.getStock()
                    )
            );
        }

        countQuery.select(cb.count(countRoot));
        countQuery.where(countPredicates.toArray(new Predicate[0]));
        Long total = entityManager
                .createQuery(countQuery)
                .getSingleResult();

        return new PageImpl<>(products, pageable, total);

    }
}