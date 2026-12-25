package com.youthconnect.youthconnect_id.user.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.youthconnect.youthconnect_id.user.dto.AdminUserUpdateRequest;
import com.youthconnect.youthconnect_id.user.service.UserManagementService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/administrator/users")
public class AdminUserManagementController {

    private static final Logger log = LoggerFactory.getLogger(AdminUserManagementController.class);

    @Autowired
    private UserManagementService userManagementService;

    @GetMapping
    public ResponseEntity<?> getAllUsers() {
        try {
            return ResponseEntity.ok(userManagementService.getAllUsers());
        } catch (Exception e) {
            log.error("Request failed: get all users", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed: " + e.getMessage());
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable int userId) {
        try {
            return ResponseEntity.ok(userManagementService.getUserById(userId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Failed: " + e.getMessage());
        }
    }

    @PutMapping("/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable int userId,
            @RequestBody AdminUserUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            boolean changesRole = request.getRoleId() != null
                    && request.getRoleId() != userManagementService.getUserById(userId).getRoleId();
            if (changesRole && !httpRequest.isUserInRole("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Failed: Only administrators can change a user's role");
            }

            return ResponseEntity.ok(userManagementService.updateUser(userId, request));
        } catch (Exception e) {
            log.error("Request failed: update user", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable int userId) {
        try {
            userManagementService.deleteUser(userId);
            return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
        } catch (Exception e) {
            log.error("Request failed: delete user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Failed: " + e.getMessage()));
        }
    }

    @PutMapping("/{userId}/approve")
    public ResponseEntity<?> approveUser(@PathVariable int userId) {
        try {
            return ResponseEntity.ok(userManagementService.approveUser(userId));
        } catch (Exception e) {
            log.error("Request failed: approve user", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Failed: " + e.getMessage()));
        }
    }

    @PutMapping("/{userId}/reject")
    public ResponseEntity<?> rejectUser(@PathVariable int userId) {
        try {
            return ResponseEntity.ok(userManagementService.rejectUser(userId));
        } catch (Exception e) {
            log.error("Request failed: reject user", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Failed: " + e.getMessage()));
        }
    }

    @PutMapping("/{userId}/deactivate")
    public ResponseEntity<?> deactivateUser(@PathVariable int userId) {
        try {
            return ResponseEntity.ok(userManagementService.deactivateUser(userId));
        } catch (Exception e) {
            log.error("Request failed: deactivate user", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @PutMapping("/{userId}/reactivate")
    public ResponseEntity<?> reactivateUser(@PathVariable int userId) {
        try {
            return ResponseEntity.ok(userManagementService.reactivateUser(userId));
        } catch (Exception e) {
            log.error("Request failed: reactivate user", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Failed: " + e.getMessage()));
        }
    }
}