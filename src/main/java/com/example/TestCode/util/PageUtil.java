package com.example.TestCode.util;

import com.example.TestCode.dto.PaginationMetadata;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageUtil {

    private PageUtil() {
    }

    public static PaginationMetadata from(Page<?> page) {

        return PaginationMetadata.builder()
                .page(page.getNumber() + 1)
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();

    }

    public static Pageable pageable(
            int page,
            int size,
            String sortBy,
            Sort.Direction direction) {

        int pageIndex = Math.max(page - 1, 0);

        return PageRequest.of(
                pageIndex,
                size,
                Sort.by(direction, sortBy)
        );
    }

    public static Pageable pageable(
            int page,
            int size) {

        int pageIndex = Math.max(page - 1, 0);

        return PageRequest.of(
                pageIndex,
                size
        );
    }

}