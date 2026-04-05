package com.example.finance_backend.service;

import com.example.finance_backend.dto.CreateUserRequest;
import com.example.finance_backend.dto.UpdateUserRequest;
import com.example.finance_backend.dto.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(CreateUserRequest request);
    UserResponse getUserById(Long id);
    List<UserResponse> getAllUsers();
    UserResponse updateUser(Long id, UpdateUserRequest request);
    void toggleUserStatus(Long id);
    void deleteUser(Long id);
}
