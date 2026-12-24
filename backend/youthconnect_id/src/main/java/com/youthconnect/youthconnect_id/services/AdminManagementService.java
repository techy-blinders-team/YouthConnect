package com.youthconnect.youthconnect_id.services;

import java.util.List;

import com.youthconnect.youthconnect_id.dto.AdminUserUpdateRequest;
import com.youthconnect.youthconnect_id.models.User;

public interface AdminManagementService {
    // Users
    List<User> getAllUsers();
    User getUserById(int userId);
    User updateUser(int userId, AdminUserUpdateRequest request);
    void deleteUser(int userId);
    User approveUser(int userId);
    User rejectUser(int userId);
    User deactivateUser(int userId);
    User reactivateUser(int userId);
}
