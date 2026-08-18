package com.example.TestCode.service.user;

import com.example.TestCode.constant.MessageConstants;
import com.example.TestCode.dto.user.UserRequest;
import com.example.TestCode.dto.user.UserResponse;
import com.example.TestCode.entity.User;
import com.example.TestCode.exception.DuplicateResourceException;
import com.example.TestCode.mapper.UserMapper;
import com.example.TestCode.repository.UserRepository;
import com.example.TestCode.util.EntityFinder;
import com.example.TestCode.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService{

    private final UserRepository repository;

    private final UserMapper mapper;

    @Override
    public UserResponse create(UserRequest request){
        log.debug("Create User {}", request.getEmail());

        if(repository.existsByEmail(request.getEmail())){
            throw new DuplicateResourceException(MessageConstants.EMAIL_ALREADY_EXISTS);
        }

        User user = mapper.toEntity(request);
        repository.save(user);

        return mapper.toResponse(user);

    }

    @Override
    public Page<UserResponse> findAll(int page, int size) {
        Pageable pageable = PageUtil.pageable(
                page,
                size
        );
        Page<User> users = repository.findAll(pageable);
        return users.map(mapper::toResponse);
    }

    @Override
    public UserResponse findById(Long id){

        User user = EntityFinder.findById(
                repository,
                id,
                MessageConstants.USER_NOT_FOUND
        );

        return mapper.toResponse(user);

    }

    @Override
    public UserResponse update(Long id, UserRequest request){

        User user = EntityFinder.findById(
                repository,
                id,
                MessageConstants.USER_NOT_FOUND
        );

        mapper.updateEntity(user, request);

        repository.save(user);

        return mapper.toResponse(user);

    }

    @Override
    public void delete(Long id){

        User user = EntityFinder.findById(
                repository,
                id,
                MessageConstants.USER_NOT_FOUND
        );

        repository.delete(user);

    }

}