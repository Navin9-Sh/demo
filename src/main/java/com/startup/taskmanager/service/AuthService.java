package com.startup.taskmanager.service;

import com.startup.taskmanager.dto.auth.AuthResponse;
import com.startup.taskmanager.dto.auth.LoginRequest;
import com.startup.taskmanager.dto.auth.SignupRequest;

public interface AuthService {
    AuthResponse signup(SignupRequest request);
    AuthResponse login(LoginRequest request);
}
