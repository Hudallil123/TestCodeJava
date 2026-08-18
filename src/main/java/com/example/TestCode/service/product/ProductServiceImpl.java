package com.example.TestCode.service.product;

import com.example.TestCode.constant.MessageConstants;
import com.example.TestCode.dto.product.ProductFilter;
import com.example.TestCode.dto.product.ProductRequest;
import com.example.TestCode.dto.product.ProductResponse;
import com.example.TestCode.entity.Order;
import com.example.TestCode.entity.Product;
import com.example.TestCode.exception.DuplicateResourceException;
import com.example.TestCode.mapper.ProductMapper;
import com.example.TestCode.repository.ProductRepository;
import com.example.TestCode.specification.ProductSpecification;
import com.example.TestCode.util.EntityFinder;
import com.example.TestCode.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;

    private final ProductMapper mapper;

    @Override
    public ProductResponse create(ProductRequest request) {
        log.debug("Create Product : {}",request.getName());

        if(repository.existsByNameIgnoreCase(request.getName())){

            throw new DuplicateResourceException(
                    MessageConstants.PRODUCT_ALREADY_EXISTS
            );

        }

        Product product = mapper.toEntity(request);

        repository.save(product);

        log.debug("Product Saved : {}",product.getId());

        return mapper.toResponse(product);
    }

    @Override
    public ProductResponse update(
            Long id,
            ProductRequest request) {

        Product product = EntityFinder.findById(
                repository,
                id,
                MessageConstants.PRODUCT_NOT_FOUND
        );

        mapper.update(product, request);
        repository.save(product);

        log.debug("Product {} updated", id);

        return mapper.toResponse(product);

    }

    @Override
    public ProductResponse findById(Long id) {
        Product product = EntityFinder.findById(
                repository,
                id,
                MessageConstants.PRODUCT_NOT_FOUND
        );
        return mapper.toResponse(product);
    }

    @Override
    public Page<ProductResponse> findAll(
            int page,
            int size,
            String sortBy,
            Sort.Direction direction) {

        Pageable pageable = PageUtil.pageable(
                page,
                size,
                sortBy,
                direction
        );

        return repository.findAll(pageable)
                .map(mapper::toResponse);
    }

    @Override
    public void delete(Long id) {

        Product product = EntityFinder.findById(
                repository,
                id,
                MessageConstants.PRODUCT_NOT_FOUND
        );

        repository.delete(product);

        log.info("Product {} deleted", id);

    }

    /** Specication Builder **/
    @Override
    public Page<ProductResponse> search(
            ProductFilter filter,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction){

        Pageable pageable = PageUtil.pageable(
                page,
                size,
                sortBy,
                direction
        );
        // Specification Builder
        return repository.findAll(
                ProductSpecification.filter(filter),
                pageable
        ).map(mapper::toResponse);

    }

    /** Criteria Builder **/
//    @Override
//    public Page<ProductResponse> search(
//            ProductFilter filter,
//            int page,
//            int size,
//            String sortBy,
//            Sort.Direction direction) {
//
//        Pageable pageable = PageUtil.pageable(
//                page,
//                size,
//                sortBy,
//                direction
//        );
//       Criteria Builder
//        return repository.search(filter, pageable)
//                .map(mapper::toResponse);
//
//    }

    /** Projection **/
    @Override
    public List<ProductSummary> summary(){
        return repository.findSummary();

    }

    @Override
    public List<Order> findAll() {
        return List.of();
    }
}
