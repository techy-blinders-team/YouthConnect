package com.youthconnect.youthconnect_id.services.implementation;

import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youthconnect.youthconnect_id.dto.AdminUserUpdateRequest;
import com.youthconnect.youthconnect_id.dto.AdminYouthProfileUpdateRequest;
import com.youthconnect.youthconnect_id.models.User;
import com.youthconnect.youthconnect_id.models.YouthClassification;
import com.youthconnect.youthconnect_id.models.YouthProfile;
import com.youthconnect.youthconnect_id.repositories.UserRepo;
import com.youthconnect.youthconnect_id.repositories.YouthClassificationRepo;
import com.youthconnect.youthconnect_id.repositories.YouthProfileRepo;
import com.youthconnect.youthconnect_id.services.AdminManagementService;

@Service
public class AdminManagementServiceImpl implements AdminManagementService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private YouthProfileRepo youthProfileRepo;

    @Autowired
    private YouthClassificationRepo youthClassificationRepo;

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

    // ── Youth Profile ─────────────────────────────────────
    @Override
    public List<YouthProfile> getAllYouthProfiles() {
        return youthProfileRepo.findAll();
    }

    @Override
    public YouthProfile getYouthProfileById(int youthId) {
        return youthProfileRepo.findById(youthId)
                .orElseThrow(() -> new RuntimeException("Youth profile not found"));
    }

    @Override
    @Transactional
    public YouthProfile updateYouthProfile(int youthId, AdminYouthProfileUpdateRequest request) {
        YouthProfile profile = youthProfileRepo.findById(youthId)
                .orElseThrow(() -> new RuntimeException("Youth profile not found"));
        profile.setFirstName(request.getFirstName());
        profile.setMiddleName(request.getMiddleName());
        profile.setLastName(request.getLastName());
        profile.setSuffix(request.getSuffix());
        profile.setGender(request.getGender());
        profile.setBirthday(request.getBirthday());
        profile.setContactNumber(request.getContactNumber());
        profile.setCompleteAddress(request.getCompleteAddress());
        profile.setCivilStatus(request.getCivilStatus());
        profile.setUpdatedAt(LocalDateTime.now());
        if (request.getBirthday() != null) {
            profile.setAge(Period.between(request.getBirthday(),
                    LocalDateTime.now().toLocalDate()).getYears());
        }

        if (request.getYouthClassification() != null) {
            AdminYouthProfileUpdateRequest.YouthClassificationUpdateRequest classificationRequest = request.getYouthClassification();

            YouthClassification classification = youthClassificationRepo.findById(youthId)
                    .orElseGet(() -> {
                        YouthClassification newClassification = new YouthClassification();
                        newClassification.setYouthId(youthId);
                        return newClassification;
                    });

            classification.setYouthClassification(classificationRequest.getYouthClassification());
            classification.setEducationBackground(classificationRequest.getEducationBackground());
            classification.setWorkStatus(classificationRequest.getWorkStatus());
            classification.setSkVoter(Boolean.TRUE.equals(classificationRequest.getSkVoter()));
            classification.setNationalVoter(Boolean.TRUE.equals(classificationRequest.getNationalVoter()));
            classification.setPastVoter(Boolean.TRUE.equals(classificationRequest.getPastVoter()));
            classification.setNumAttended(classificationRequest.getNumAttended() == null ? 0 : classificationRequest.getNumAttended());
            classification.setNonAttendedReason(classificationRequest.getNonAttendedReason());

            youthClassificationRepo.save(classification);
        }

        return youthProfileRepo.save(profile);
    }

    @Override
    @Transactional
    public User deactivateYouthProfile(int youthId) {
        YouthProfile profile = youthProfileRepo.findById(youthId)
                .orElseThrow(() -> new RuntimeException("Youth profile not found"));

        User user = userRepo.findByYouthId(profile.getYouthId())
                .orElseThrow(() -> new RuntimeException("Linked user account not found"));

        user.setActive(false);
        return userRepo.save(user);
    }

    @Override
    public void deleteYouthProfile(int youthId) {
        YouthProfile profile = youthProfileRepo.findById(youthId)
                .orElseThrow(() -> new RuntimeException("Youth profile not found"));
        youthProfileRepo.delete(profile);
    }
}
