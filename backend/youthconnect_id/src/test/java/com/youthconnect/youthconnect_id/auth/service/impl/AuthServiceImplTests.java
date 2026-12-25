package com.youthconnect.youthconnect_id.auth.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import com.youthconnect.youthconnect_id.auth.dto.RegistrationRequest;
import com.youthconnect.youthconnect_id.auth.service.AuthService;
import com.youthconnect.youthconnect_id.email.service.EmailService;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.user.repository.UserRepo;
import com.youthconnect.youthconnect_id.youth.enums.EducationBackground;
import com.youthconnect.youthconnect_id.youth.enums.WorkStatus;
import com.youthconnect.youthconnect_id.youth.enums.YouthClassificationType;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceImplTests {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepo userRepo;

    @MockitoBean
    private EmailService emailService;

    @Test
    void notifiesSkOfficialsOfNewAndRepeatedRegistrations() {
        RegistrationRequest request = new RegistrationRequest();
        request.setEmail("ana@test.local");
        request.setPassword("Passw0rd!");
        request.setFirstName("Ana");
        request.setLastName("Cruz");
        request.setYouthClassification(YouthClassificationType.IN_SCHOOL_YOUTH);
        request.setEducationBackground(EducationBackground.COLLEGE_LEVEL);
        request.setWorkStatus(WorkStatus.UNEMPLOYED);

        assertThat(authService.registerUser(request).isSuccess()).isTrue();
        verify(emailService).notifySkOfficialsNewUser(any(User.class), eq("Ana Cruz"));

        userRepo.findByEmail("ana@test.local").orElseThrow().setStatus(User.STATUS_REJECTED);

        assertThat(authService.registerUser(request).isSuccess()).isTrue();
        verify(emailService, times(2)).notifySkOfficialsNewUser(any(User.class), eq("Ana Cruz"));
    }
}
