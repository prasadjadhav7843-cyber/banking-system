
package com.banking.authenticationservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import com.banking.authenticationservice.dto.AuthResponse;
import com.banking.authenticationservice.dto.LoginRequest;
import com.banking.authenticationservice.dto.RegisterRequest;
import com.banking.authenticationservice.dto.VerifyOtpRequest;
import com.banking.authenticationservice.service.AuthService;
import com.banking.authenticationservice.service.RegistrationOtpService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final RegistrationOtpService registrationOtpService;

    public AuthController(
            AuthService authService,
            RegistrationOtpService registrationOtpService) {

        this.authService = authService;
        this.registrationOtpService = registrationOtpService;
    }

    @PostMapping("/register/request-otp")
    public ResponseEntity<String> requestRegistrationOtp(
            @Valid @RequestBody RegisterRequest request) {

        try {
            System.out.println(">>> REQUEST OTP CONTROLLER REACHED");

            registrationOtpService.requestOtp(request);

            System.out.println(">>> OTP REQUEST COMPLETED");

            return ResponseEntity.ok("OTP sent successfully to your email");

        } catch (ResponseStatusException ex) {

            System.out.println(">>> OTP ERROR: " + ex.getReason());

            return ResponseEntity
                    .status(ex.getStatusCode())
                    .body(ex.getReason());
        }
    }

    @PostMapping("/register/verify-otp")
    @ResponseStatus(HttpStatus.CREATED)
    public String verifyRegistrationOtp(
            @Valid @RequestBody VerifyOtpRequest request) {

        registrationOtpService.verifyOtp(request);

        return "Email verified and user registered successfully";
    }

    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request) {

        return authService.login(request);
    }
}
