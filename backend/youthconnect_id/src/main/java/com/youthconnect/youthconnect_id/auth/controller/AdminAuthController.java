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

import com.youthconnect.youthconnect_id.auth.dto.AdminLoginRequest;
import com.youthconnect.youthconnect_id.auth.dto.AdminLoginResponse;
import com.youthconnect.youthconnect_id.auth.dto.SkOfficialLoginRequest;
import com.youthconnect.youthconnect_id.auth.dto.SkOfficialLoginResponse;
import com.youthconnect.youthconnect_id.auth.service.AdminAuthService;
import com.youthconnect.youthconnect_id.ratelimit.LoginAttempts;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private static final Logger log = LoggerFactory.getLogger(AdminAuthController.class);

    @Autowired
    private AdminAuthService adminAuthService;

    @Autowired
    private LoginAttempts loginAttempts;

    @PostMapping("/sk-official/login")
    public ResponseEntity<SkOfficialLoginResponse> skOfficialLogin(
            @RequestBody SkOfficialLoginRequest request) {
        if (!loginAttempts.start("sk-official", request.getEmail())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(new SkOfficialLoginResponse(false, LoginAttempts.BLOCKED_MESSAGE));
        }
        try {
            SkOfficialLoginResponse response = adminAuthService.loginSkOfficial(request);
            if (response.isSuccess()) {
                loginAttempts.succeeded("sk-official", request.getEmail());
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } catch (Exception e) {
            log.error("Request failed: SK official login", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new SkOfficialLoginResponse(false, "Login failed: " + e.getMessage()));
        }
    }

    @PostMapping("/administrator/login")
    public ResponseEntity<AdminLoginResponse> administratorLogin(
            @RequestBody AdminLoginRequest request) {
        if (!loginAttempts.start("administrator", request.getEmail())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(new AdminLoginResponse(false, LoginAttempts.BLOCKED_MESSAGE));
        }
        try {
            AdminLoginResponse response = adminAuthService.loginAdministrator(request);
            if (response.isSuccess()) {
                loginAttempts.succeeded("administrator", request.getEmail());
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } catch (Exception e) {
            log.error("Request failed: administrator login", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new AdminLoginResponse(false, "Login failed: " + e.getMessage()));
        }
    }
}