package com.youthconnect.youthconnect_id.user.service;

import java.util.List;
import java.util.Map;

import com.youthconnect.youthconnect_id.user.dto.PendingUserResponse;

public interface UserApprovalService {
    List<PendingUserResponse> getPendingUsers();
    /** Records the SK official with this email as the approver, or nobody for an administrator. */
    boolean approveUser(int userId, String approverEmail);
    boolean rejectUser(int userId, String reason);
    Map<String, Object> getUserById(int userId);
}
