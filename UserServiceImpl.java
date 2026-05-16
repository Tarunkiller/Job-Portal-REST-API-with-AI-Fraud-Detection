package com.hexagon.jobportal.service.impl;

import com.hexagon.jobportal.dto.UserResponse;
import com.hexagon.jobportal.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Override
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return new PageImpl<>(List.of());
    }

    @Override
    public void banUser(Long id) {
    }
}
