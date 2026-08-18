package com.example.TestCode.service.user;

import com.example.TestCode.dto.UserRequest;
import com.example.TestCode.dto.UserResponse;
import org.springframework.data.domain.Page;

public interface UserService {

    UserResponse create(UserRequest request);

    Page<UserResponse> findAll(int page, int size);

    UserResponse findById(Long id);

    UserResponse update(Long id,UserRequest request);

    void delete(Long id);

}