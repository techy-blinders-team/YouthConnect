package com.youthconnect.youthconnect_id.auth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.youthconnect.youthconnect_id.auth.dto.LoginRequest;
import com.youthconnect.youthconnect_id.auth.dto.LoginResponse;
import com.youthconnect.youthconnect_id.auth.dto.RegistrationRequest;
import com.youthconnect.youthconnect_id.auth.dto.RegistrationResponse;
import com.youthconnect.youthconnect_id.auth.service.AuthService;
import com.youthconnect.youthconnect_id.ratelimit.LoginAttempts;
import com.youthconnect.youthconnect_id.ratelimit.RateLimit;
import com.youthconnect.youthconnect_id.ratelimit.RateLimitType;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @Autowired
    private LoginAttempts loginAttempts;

    @PostMapping("/register")
    @RateLimit(type = RateLimitType.REGISTRATION, useIpAddress = true)
    public ResponseEntity<RegistrationResponse> register(@RequestBody RegistrationRequest request) {
        try {
            RegistrationResponse response = authService.registerUser(request);
            if (response.isSuccess()) {
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } catch (Exception e) {
            log.error("Request failed: register", e);
            RegistrationResponse errorResponse = new RegistrationResponse(false, 
                "Registration failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/login")
    @RateLimit(type = RateLimitType.LOGIN, useIpAddress = true)
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        if (!loginAttempts.start("youth", request.getEmail())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(new LoginResponse(false, LoginAttempts.BLOCKED_MESSAGE));
        }
        try {
            LoginResponse response = authService.loginUser(request);
            
            if (response.isSuccess()) {
                loginAttempts.succeeded("youth", request.getEmail());
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } catch (Exception e) {
            LoginResponse errorResponse = new LoginResponse(false, "Login failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}