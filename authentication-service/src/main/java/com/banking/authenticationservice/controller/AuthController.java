package com.banking.authenticationservice.controller;

import com.banking.authenticationservice.dto.AuthResponse;
import com.banking.authenticationservice.dto.LoginRequest;
import com.banking.authenticationservice.dto.RegisterRequest;
import com.banking.authenticationservice.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    // dependency injection throw constructor
    public AuthController(AuthService authService) {

        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public String register(@Valid @RequestBody RegisterRequest request) {

        authService.register(request);

        return "User registered successfully";
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }
}