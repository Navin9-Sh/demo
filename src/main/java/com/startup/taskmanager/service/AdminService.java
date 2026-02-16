package com.startup.taskmanager.service;

import com.startup.taskmanager.dto.user.UserResponse;
import org.springframework.data.domain.Page;

public interface AdminService {
    Page<UserResponse> listUsers(int page, int size, String search);
    UserResponse toggleUserActive(Long userId, boolean active);
}
