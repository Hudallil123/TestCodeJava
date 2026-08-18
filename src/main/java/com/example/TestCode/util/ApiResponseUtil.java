package com.example.TestCode.util;

import com.example.TestCode.dto.ApiResponse;
import com.example.TestCode.dto.PaginationMetadata;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

public final class ApiResponseUtil {

    private ApiResponseUtil(){}

    public static <T> ResponseEntity<ApiResponse<T>> success(
            T data,
            String message){

        return ResponseEntity.ok(
                ApiResponse.<T>builder()
                        .success(true)
                        .status(HttpStatus.OK.value())
                        .message(message)
                        .data(data)
                        .build());

    }

    public static <T> ResponseEntity<ApiResponse<T>> created(
            T data,
            String message){

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ApiResponse.<T>builder()
                                .success(true)
                                .status(HttpStatus.CREATED.value())
                                .message(message)
                                .data(data)
                                .build());

    }

    public static <T> ResponseEntity<ApiResponse<T>> update(
            T data,
            String message){

        return ResponseEntity.status(HttpStatus.OK)
                .body(
                        ApiResponse.<T>builder()
                                .success(true)
                                .status(HttpStatus.OK.value())
                                .message(message)
                                .data(data)
                                .build());

    }

    public static ResponseEntity<ApiResponse<Void>> deleted(String message) {

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .status(HttpStatus.OK.value())
                        .message(message)
                        .build()
        );
    }

    public static <T> ResponseEntity<ApiResponse<List<T>>> successPage(
            List<T> data,
            PaginationMetadata metadata,
            String message) {

        return ResponseEntity.ok(
                ApiResponse.<List<T>>builder()
                        .success(true)
                        .status(HttpStatus.OK.value())
                        .message(message)
                        .data(data)
                        .metadata(metadata)
                        .build()
        );
    }

}