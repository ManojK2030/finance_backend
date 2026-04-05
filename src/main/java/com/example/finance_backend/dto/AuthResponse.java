package com.example.finance_backend.dto;

import com.example.finance_backend.enums.Role;
import lombok.*;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String tokenType;
    private String username;
    private String email;
    private String fullName;
    private Role role;
}
