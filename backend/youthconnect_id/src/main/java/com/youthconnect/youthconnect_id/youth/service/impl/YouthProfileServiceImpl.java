package com.youthconnect.youthconnect_id.youth.service.impl;

import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.user.repository.UserRepo;
import com.youthconnect.youthconnect_id.youth.dto.AdminYouthProfileUpdateRequest;
import com.youthconnect.youthconnect_id.youth.model.YouthClassification;
import com.youthconnect.youthconnect_id.youth.model.YouthProfile;
import com.youthconnect.youthconnect_id.youth.repository.YouthClassificationRepo;
import com.youthconnect.youthconnect_id.youth.repository.YouthProfileRepo;
import com.youthconnect.youthconnect_id.youth.service.YouthProfileService;

@Service
public class YouthProfileServiceImpl implements YouthProfileService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private YouthProfileRepo youthProfileRepo;

    @Autowired
    private YouthClassificationRepo youthClassificationRepo;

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
