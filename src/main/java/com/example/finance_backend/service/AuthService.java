package com.example.finance_backend.service;
import com.example.finance_backend.dto.AuthResponse;
import com.example.finance_backend.dto.LoginRequest;

public interface AuthService {
    AuthResponse login(LoginRequest request);
}
