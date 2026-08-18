package com.example.TestCode.controller;

import com.example.TestCode.constant.MessageConstants;
import com.example.TestCode.dto.ApiResponse;
import com.example.TestCode.dto.user.UserRequest;
import com.example.TestCode.dto.user.UserResponse;
import com.example.TestCode.service.user.UserService;
import com.example.TestCode.util.ApiResponseUtil;
import com.example.TestCode.util.PageUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> create(
            @Valid @RequestBody UserRequest request){

        UserResponse response = service.create(request);

        return ApiResponseUtil.created(
                response,
                MessageConstants.USER_CREATED
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<UserResponse> users = service.findAll(page, size);
        return ApiResponseUtil.successPage(
                users.getContent(),
                PageUtil.from(users),
                MessageConstants.USERS_FOUND
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> findById(
            @PathVariable Long id){
        UserResponse response = service.findById(id);
        return ApiResponseUtil.success(
                response,
                MessageConstants.USER_FOUND
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request){
        UserResponse response = service.update(id, request);
        return ApiResponseUtil.update(
                response,
                MessageConstants.USER_UPDATED
        );

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id){
        service.delete(id);
        return ApiResponseUtil.deleted(
                MessageConstants.USER_DELETED
        );

    }

}