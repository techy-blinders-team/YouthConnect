package com.youthconnect.youthconnect_id.auth.service.impl;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youthconnect.youthconnect_id.auth.service.PasswordResetService;
import com.youthconnect.youthconnect_id.email.service.EmailService;
import com.youthconnect.youthconnect_id.skofficial.model.SkOfficialsUser;
import com.youthconnect.youthconnect_id.skofficial.repository.SkOfficialRepo;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.user.repository.UserRepo;
import com.youthconnect.youthconnect_id.youth.repository.YouthProfileRepo;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private SkOfficialRepo skOfficialRepo;

    @Autowired
    private YouthProfileRepo youthProfileRepo;

    @Autowired
    private EmailService emailService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void initiatePasswordReset(String email, boolean isSkOfficial) {
        if (isSkOfficial) {
            Optional<SkOfficialsUser> userOpt = skOfficialRepo.findByEmail(email);
            if (userOpt.isEmpty()) {
                // Don't reveal if email exists or not for security
                return;
            }

            SkOfficialsUser user = userOpt.get();
            String resetToken = UUID.randomUUID().toString();
            user.setResetToken(resetToken);
            user.setResetTokenExpiry(LocalDateTime.now().plusHours(1)); // Token valid for 1 hour
            skOfficialRepo.save(user);

            emailService.sendPasswordResetEmail(email, user.getFirstName(), resetToken, true);
        } else {
            Optional<User> userOpt = userRepo.findByEmail(email);
            if (userOpt.isEmpty()) {
                // Don't reveal if email exists or not for security
                return;
            }

            User user = userOpt.get();
            String resetToken = UUID.randomUUID().toString();
            user.setResetToken(resetToken);
            user.setResetTokenExpiry(LocalDateTime.now().plusHours(1)); // Token valid for 1 hour
            userRepo.save(user);

            // Get youth profile to get first name
            String firstName = "User"; // Default
            try {
                var youthProfile = youthProfileRepo.findById(user.getYouthId());
                if (youthProfile.isPresent()) {
                    firstName = youthProfile.get().getFirstName();
                }
            } catch (Exception e) {
                log.error("Could not fetch youth profile", e);
            }

            emailService.sendPasswordResetEmail(email, firstName, resetToken, false);
        }
    }

    @Override
    @Transactional
    public void resetPassword(String token, String newPassword, boolean isSkOfficial) {
        if (isSkOfficial) {
            Optional<SkOfficialsUser> userOpt = skOfficialRepo.findByResetToken(token);
            if (userOpt.isEmpty()) {
                throw new RuntimeException("Invalid or expired reset token");
            }

            SkOfficialsUser user = userOpt.get();
            
            // Check if token is expired
            if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
                throw new RuntimeException("Reset token has expired");
            }

            // Update password
            user.setPasswordHash(passwordEncoder.encode(newPassword));
            user.setResetToken(null);
            user.setResetTokenExpiry(null);
            skOfficialRepo.save(user);

        } else {
            Optional<User> userOpt = userRepo.findByResetToken(token);
            if (userOpt.isEmpty()) {
                throw new RuntimeException("Invalid or expired reset token");
            }

            User user = userOpt.get();
            
            // Check if token is expired
            if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
                throw new RuntimeException("Reset token has expired");
            }

            // Update password
            user.setPasswordHash(passwordEncoder.encode(newPassword));
            user.setResetToken(null);
            user.setResetTokenExpiry(null);
            userRepo.save(user);

        }
    }

    @Override
    public boolean validateResetToken(String token, boolean isSkOfficial) {
        if (isSkOfficial) {
            Optional<SkOfficialsUser> userOpt = skOfficialRepo.findByResetToken(token);
            if (userOpt.isEmpty()) {
                return false;
            }
            SkOfficialsUser user = userOpt.get();
            return user.getResetTokenExpiry() != null && user.getResetTokenExpiry().isAfter(LocalDateTime.now());
        } else {
            Optional<User> userOpt = userRepo.findByResetToken(token);
            if (userOpt.isEmpty()) {
                return false;
            }
            User user = userOpt.get();
            return user.getResetTokenExpiry() != null && user.getResetTokenExpiry().isAfter(LocalDateTime.now());
        }
    }
}
