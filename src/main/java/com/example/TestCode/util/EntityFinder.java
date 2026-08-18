package com.example.TestCode.util;

import com.example.TestCode.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

public final class EntityFinder {

    private EntityFinder() {
    }

    public static <T, ID> T findById(
            JpaRepository<T, ID> repository,
            ID id,
            String message) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(message));

    }

}