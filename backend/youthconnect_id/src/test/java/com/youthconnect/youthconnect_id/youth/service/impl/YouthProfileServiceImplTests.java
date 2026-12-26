package com.youthconnect.youthconnect_id.youth.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.youthconnect.youthconnect_id.support.ServiceTestSupport;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.youth.dto.AdminYouthProfileUpdateRequest;
import com.youthconnect.youthconnect_id.youth.model.YouthClassification;
import com.youthconnect.youthconnect_id.youth.repository.YouthClassificationRepo;
import com.youthconnect.youthconnect_id.youth.service.YouthProfileService;

class YouthProfileServiceImplTests extends ServiceTestSupport {

    @Autowired
    private YouthProfileService youthProfileService;

    @Autowired
    private YouthClassificationRepo youthClassificationRepo;

    @Test
    void worksOutTheAgeFromTheBirthday() {
        int youthId = createYouth("Ana", User.STATUS_APPROVED).getYouthId();
        AdminYouthProfileUpdateRequest request = new AdminYouthProfileUpdateRequest();
        request.setFirstName("Anna");
        request.setBirthday(LocalDate.now().minusYears(20).plusDays(1));

        youthProfileService.updateYouthProfile(youthId, request);

        assertThat(youthProfileService.getYouthProfileById(youthId)).satisfies(profile -> {
            assertThat(profile.getFirstName()).isEqualTo("Anna");
            assertThat(profile.getAge()).isEqualTo(19);
        });
    }

    @Test
    void addsAMissingClassification() {
        int youthId = createYouth("Ana", User.STATUS_APPROVED).getYouthId();
        AdminYouthProfileUpdateRequest request = new AdminYouthProfileUpdateRequest();
        AdminYouthProfileUpdateRequest.YouthClassificationUpdateRequest classification =
                new AdminYouthProfileUpdateRequest.YouthClassificationUpdateRequest();
        classification.setSkVoter(true);
        request.setYouthClassification(classification);

        youthProfileService.updateYouthProfile(youthId, request);

        YouthClassification saved = youthClassificationRepo.findById(youthId).orElseThrow();
        assertThat(saved.isSkVoter()).isTrue();
        assertThat(saved.isNationalVoter()).isFalse();
        assertThat(saved.getNumAttended()).isZero();
    }

    @Test
    void deactivatingKeepsTheProfile() {
        User user = createYouth("Ana", User.STATUS_APPROVED);

        assertThat(youthProfileService.deactivateYouthProfile(user.getYouthId()).isActive()).isFalse();
        assertThat(youthProfileService.getYouthProfileById(user.getYouthId())).isNotNull();
        assertThatThrownBy(() -> youthProfileService.deactivateYouthProfile(-1)).hasMessageContaining("not found");
    }
}
