package com.bookstore.bookstores.controller;

import com.bookstore.bookstores.dto.request.LoginRequest;
import com.bookstore.bookstores.dto.request.RegisterRequest;
import com.bookstore.bookstores.dto.response.AuthResponse;
import com.bookstore.bookstores.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")        // tiền tố chung cho cả 2 endpoint
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(@RequestBody @Valid RegisterRequest req ){
        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login( @RequestBody @Valid LoginRequest req ){
        return authService.login(req);
    }

}
   