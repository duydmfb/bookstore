package com.bookstore.bookstores.dto.response;

import com.bookstore.bookstores.enums.Role;
import lombok.Data;

@Data
public class AuthResponse {

    private String token;

    private String hoTen;

    private String email;

    private Role role;
}
