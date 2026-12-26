package com.youthconnect.youthconnect_id.support;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import com.youthconnect.youthconnect_id.email.service.EmailService;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.user.repository.UserRepo;
import com.youthconnect.youthconnect_id.youth.model.YouthProfile;
import com.youthconnect.youthconnect_id.youth.repository.YouthProfileRepo;

/** Runs the services on an in-memory database that is rolled back after each test. Sends no emails. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public abstract class ServiceTestSupport {

    @Autowired
    protected UserRepo userRepo;

    @Autowired
    protected YouthProfileRepo youthProfileRepo;

    @MockitoBean
    protected EmailService emailService;

    protected User createYouth(String firstName, String status) {
        YouthProfile profile = new YouthProfile();
        profile.setFirstName(firstName);
        profile.setLastName("Cruz");
        int youthId = youthProfileRepo.saveAndFlush(profile).getYouthId();

        User user = new User();
        user.setYouthId(youthId);
        user.setRoleId(1);
        user.setEmail(firstName.toLowerCase() + "@test.local");
        user.setPasswordHash("hash");
        user.setStatus(status);
        user.setActive(User.STATUS_APPROVED.equals(status));
        user.setCreatedAt(LocalDateTime.now());
        return userRepo.saveAndFlush(user);
    }
}
