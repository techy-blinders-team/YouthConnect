package com.youthconnect.youthconnect_id.user.service;

import java.util.List;

import com.youthconnect.youthconnect_id.user.dto.AdminUserUpdateRequest;
import com.youthconnect.youthconnect_id.user.model.User;

public interface UserManagementService {
    List<User> getAllUsers();
    User getUserById(int userId);
    User updateUser(int userId, AdminUserUpdateRequest request);
    void deleteUser(int userId);
    User approveUser(int userId);
    User rejectUser(int userId);
    User deactivateUser(int userId);
    User reactivateUser(int userId);
}
