package com.youthconnect.youthconnect_id.user.service;

import java.util.List;
import java.util.Map;

import com.youthconnect.youthconnect_id.user.dto.PendingUserResponse;

public interface UserApprovalService {
    List<PendingUserResponse> getPendingUsers();
    boolean approveUser(int userId, int approvedByAdminId);
    boolean rejectUser(int userId, String reason);
    Map<String, Object> getUserById(int userId);
}
