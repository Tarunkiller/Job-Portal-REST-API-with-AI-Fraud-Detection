package com.hexagon.jobportal.service;

import com.hexagon.jobportal.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    Page<UserResponse> getAllUsers(Pageable pageable);
    void banUser(Long id);
}
