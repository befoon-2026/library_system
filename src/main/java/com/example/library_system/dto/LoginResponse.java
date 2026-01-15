package com.example.library_system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    
    private String token;
    private String userType; // ADMIN, LIBRARIAN, MEMBER
    private String username;
    private Long id;
}
