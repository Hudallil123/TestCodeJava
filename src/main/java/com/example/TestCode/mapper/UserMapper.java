package com.example.TestCode.mapper;

import com.example.TestCode.dto.user.UserRequest;
import com.example.TestCode.dto.user.UserResponse;
import com.example.TestCode.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRequest request){

        return User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .build();

    }

    public UserResponse toResponse(User user){

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .build();

    }

    public void updateEntity(User user, UserRequest request){

        user.setName(request.getName());
        user.setEmail(request.getEmail());

    }

}