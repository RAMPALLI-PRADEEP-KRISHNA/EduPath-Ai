package com.edupath.ai.service;

import com.edupath.ai.dto.auth.AuthResponse;
import com.edupath.ai.dto.auth.LoginRequest;
import com.edupath.ai.dto.auth.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
