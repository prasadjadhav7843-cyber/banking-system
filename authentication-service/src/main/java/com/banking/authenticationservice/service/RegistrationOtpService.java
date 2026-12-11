
package com.banking.authenticationservice.service;

import com.banking.authenticationservice.dto.RegisterRequest;
import com.banking.authenticationservice.dto.VerifyOtpRequest;
import com.banking.authenticationservice.entity.Role;
import com.banking.authenticationservice.entity.User;
import com.banking.authenticationservice.repository.UserRepository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class RegistrationOtpService {

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int RESEND_COOLDOWN_SECONDS = 60;
    private static final int MAX_ATTEMPTS = 5;

    private final StringRedisTemplate redisTemplate;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    public RegistrationOtpService(
            StringRedisTemplate redisTemplate,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            EmailService emailService) {

        this.redisTemplate = redisTemplate;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    // STEP 1: Request OTP
    public void requestOtp(RegisterRequest request) {

        System.out.println("STEP 1: OTP SERVICE STARTED");

        String email = normalizeEmail(request.email());

        System.out.println("STEP 2: EMAIL = " + email);

        // Check whether email already exists
        boolean exists = userRepository.existsByEmail(email);

        System.out.println("STEP 3: EMAIL EXISTS = " + exists);

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This email is already registered. Please login."
            );
        }

        System.out.println("STEP 4: EMAIL AVAILABLE");

        // Apply 60-second resend cooldown
        String cooldownKey = "registration:cooldown:" + email;

        Boolean cooldownStarted = redisTemplate.opsForValue()
                .setIfAbsent(
                        cooldownKey,
                        "1",
                        Duration.ofSeconds(RESEND_COOLDOWN_SECONDS)
                );

        System.out.println("STEP 5: REDIS COOLDOWN = " + cooldownStarted);

        if (!Boolean.TRUE.equals(cooldownStarted)) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Please wait 60 seconds before requesting another OTP."
            );
        }

        // Generate six-digit OTP
        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        String registrationKey = "registration:otp:" + email;

        // Store hashed OTP and password in Redis
        Map<String, String> pendingRegistration = new HashMap<>();

        pendingRegistration.put(
                "otpHash",
                passwordEncoder.encode(otp)
        );

        pendingRegistration.put(
                "passwordHash",
                passwordEncoder.encode(request.password())
        );

        pendingRegistration.put("attempts", "0");

        try {

            redisTemplate.opsForHash().putAll(
                    registrationKey,
                    pendingRegistration
            );

            redisTemplate.expire(
                    registrationKey,
                    Duration.ofMinutes(OTP_EXPIRY_MINUTES)
            );

            System.out.println("STEP 6: OTP STORED IN REDIS");

            // Send OTP to email
            emailService.sendRegistrationOtp(email, otp);

            System.out.println("STEP 7: OTP EMAIL SENT SUCCESSFULLY");

        } catch (Exception exception) {

            // Clean up if Redis or email operation fails
            redisTemplate.delete(registrationKey);
            redisTemplate.delete(cooldownKey);

            exception.printStackTrace();

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to send OTP. Please try again.",
                    exception
            );
        }
    }

    // STEP 2: Verify OTP and register user
    public void verifyOtp(VerifyOtpRequest request) {

        String email = normalizeEmail(request.email());

        String registrationKey = "registration:otp:" + email;

        Map<Object, Object> registrationData =
                redisTemplate.opsForHash().entries(registrationKey);

        if (registrationData.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OTP expired or registration not found. Please request a new OTP."
            );
        }

        String otpHash = (String) registrationData.get("otpHash");
        String passwordHash = (String) registrationData.get("passwordHash");
        String attemptsValue = (String) registrationData.get("attempts");

        int attempts = Integer.parseInt(attemptsValue);

        if (attempts >= MAX_ATTEMPTS) {

            redisTemplate.delete(registrationKey);

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Maximum OTP attempts reached. Please request a new OTP."
            );
        }

        // Verify OTP
        if (!passwordEncoder.matches(request.otp(), otpHash)) {

            attempts++;

            if (attempts >= MAX_ATTEMPTS) {

                redisTemplate.delete(registrationKey);

                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Maximum OTP attempts reached. Please request a new OTP."
                );
            }

            redisTemplate.opsForHash().put(
                    registrationKey,
                    "attempts",
                    String.valueOf(attempts)
            );

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid OTP. Attempts remaining: "
                            + (MAX_ATTEMPTS - attempts)
            );
        }

        // Check email again before registration
        if (userRepository.existsByEmail(email)) {

            redisTemplate.delete(registrationKey);
            redisTemplate.delete("registration:cooldown:" + email);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This email is already registered. Please login."
            );
        }

        // Create user
        User user = User.builder()
                .email(email)
                .password(passwordHash)
                .role(Role.CUSTOMER)
                .enabled(true)
                .build();

        userRepository.save(user);

        // Clear OTP data after successful registration
        redisTemplate.delete(registrationKey);
        redisTemplate.delete("registration:cooldown:" + email);

        System.out.println("USER REGISTERED SUCCESSFULLY: " + email);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
