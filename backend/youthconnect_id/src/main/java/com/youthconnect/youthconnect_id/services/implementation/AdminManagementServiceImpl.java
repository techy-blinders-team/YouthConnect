package com.youthconnect.youthconnect_id.services.implementation;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youthconnect.youthconnect_id.dto.AdminUserUpdateRequest;
import com.youthconnect.youthconnect_id.models.User;
import com.youthconnect.youthconnect_id.repositories.UserRepo;
import com.youthconnect.youthconnect_id.services.AdminManagementService;

@Service
public class AdminManagementServiceImpl implements AdminManagementService {

    @Autowired
    private UserRepo userRepo;

    // ── Users ─────────────────────────────────────────────
    @Override
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    @Override
    public User getUserById(int userId) {
        return userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    @Transactional
    public User updateUser(int userId, AdminUserUpdateRequest request) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }

        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }

        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }

        if (request.getRoleId() != null) {
            user.setRoleId(request.getRoleId());
        }

        if (User.STATUS_APPROVED.equalsIgnoreCase(user.getStatus())) {
            user.setActive(true);
        } else if (User.STATUS_REJECTED.equalsIgnoreCase(user.getStatus())) {
            user.setActive(false);
        }

        return userRepo.save(user);
    }

    @Override
    public void deleteUser(int userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        userRepo.delete(user);
    }

    @Override
    @Transactional
    public User approveUser(int userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus(User.STATUS_APPROVED);
        user.setActive(true);
        return userRepo.save(user);
    }

    @Override
    @Transactional
    public User rejectUser(int userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus(User.STATUS_REJECTED);
        user.setActive(false);
        return userRepo.save(user);
    }

    @Override
    @Transactional
    public User deactivateUser(int userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(false);
        return userRepo.save(user);
    }

    @Override
    @Transactional
    public User reactivateUser(int userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(true);
        return userRepo.save(user);
    }
}
