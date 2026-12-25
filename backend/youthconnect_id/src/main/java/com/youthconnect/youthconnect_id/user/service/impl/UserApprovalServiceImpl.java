package com.youthconnect.youthconnect_id.user.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youthconnect.youthconnect_id.email.service.EmailService;
import com.youthconnect.youthconnect_id.user.dto.PendingUserResponse;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.user.repository.UserRepo;
import com.youthconnect.youthconnect_id.user.service.UserApprovalService;
import com.youthconnect.youthconnect_id.youth.model.YouthProfile;
import com.youthconnect.youthconnect_id.youth.repository.YouthProfileRepo;

@Service
public class UserApprovalServiceImpl implements UserApprovalService {

    private static final Logger log = LoggerFactory.getLogger(UserApprovalServiceImpl.class);

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private YouthProfileRepo youthProfileRepo;

    @Autowired
    private EmailService emailService;

    @Override
    public List<PendingUserResponse> getPendingUsers() {
        List<User> pendingUsers = userRepo.findByStatusOrderByCreatedAtDesc(User.STATUS_PENDING);
        List<PendingUserResponse> responses = new ArrayList<>();

        for (User user : pendingUsers) {
            PendingUserResponse response = new PendingUserResponse();
            response.setUserId(user.getUserId());
            response.setYouthId(user.getYouthId());
            response.setEmail(user.getEmail());
            response.setStatus(user.getStatus());
            response.setCreatedAt(user.getCreatedAt());

            // Get youth profile details
            Optional<YouthProfile> profileOpt = youthProfileRepo.findById(user.getYouthId());
            if (profileOpt.isPresent()) {
                YouthProfile profile = profileOpt.get();
                response.setFirstName(profile.getFirstName());
                response.setLastName(profile.getLastName());
                response.setContactNumber(profile.getContactNumber());
            }

            responses.add(response);
        }

        return responses;
    }

    @Override
    public boolean approveUser(int userId, Integer approverId) {
        Optional<User> userOpt = userRepo.findById(userId);
        
        if (userOpt.isEmpty()) {
            return false;
        }

        User user = userOpt.get();
        // Get youth profile for name
        Optional<YouthProfile> profileOpt = youthProfileRepo.findById(user.getYouthId());
        String firstName = "User";
        if (profileOpt.isPresent()) {
            firstName = profileOpt.get().getFirstName();
        }
        // Update user status in a transaction
        boolean updated = updateUserStatus(user, approverId);
        
        if (!updated) {
            return false;
        }
        
        // Send approval email AFTER transaction commits
        try {
            emailService.sendApprovalEmail(user.getEmail(), firstName);
        } catch (Exception e) {
            log.error("Failed to send approval email", e);
        }

        return true;
    }
    
    @Transactional
    private boolean updateUserStatus(User user, Integer approverId) {
        try {
            // Update user status
            user.setStatus(User.STATUS_APPROVED);
            user.setActive(true);
            user.setApprovedBy(approverId);
            user.setApprovedAt(LocalDateTime.now());
            userRepo.save(user);
            return true;
        } catch (Exception e) {
            log.error("Failed to update user status", e);
            return false;
        }
    }

    @Override
    public boolean rejectUser(int userId, String reason) {
        Optional<User> userOpt = userRepo.findById(userId);
        
        if (userOpt.isEmpty()) {
            return false;
        }

        User user = userOpt.get();
        // Get youth profile for name
        Optional<YouthProfile> profileOpt = youthProfileRepo.findById(user.getYouthId());
        String firstName = "User";
        if (profileOpt.isPresent()) {
            firstName = profileOpt.get().getFirstName();
        }
        // Update user status in a transaction
        boolean updated = updateUserStatusRejected(user, reason);
        
        if (!updated) {
            return false;
        }
        
        // Send rejection email AFTER transaction commits
        try {
            emailService.sendRejectionEmail(user.getEmail(), firstName, reason);
        } catch (Exception e) {
            log.error("Failed to send rejection email", e);
        }

        return true;
    }

    @Override
    public Map<String, Object> getUserById(int userId) {
        Optional<User> userOpt = userRepo.findById(userId);
        
        if (userOpt.isEmpty()) {
            return null;
        }

        User user = userOpt.get();
        Map<String, Object> userMap = new java.util.HashMap<>();
        userMap.put("userId", user.getUserId());
        userMap.put("youthId", user.getYouthId());
        userMap.put("email", user.getEmail());
        userMap.put("roleId", user.getRoleId());
        userMap.put("isActive", user.isActive());
        userMap.put("status", user.getStatus());
        userMap.put("createdAt", user.getCreatedAt().toString());
        
        return userMap;
    }
    
    @Transactional
    private boolean updateUserStatusRejected(User user, String reason) {
        try {
            // Update user status
            user.setStatus(User.STATUS_REJECTED);
            user.setActive(false);
            user.setRejectionReason(reason);
            userRepo.save(user);
            return true;
        } catch (Exception e) {
            log.error("Failed to update user status", e);
            return false;
        }
    }
}
