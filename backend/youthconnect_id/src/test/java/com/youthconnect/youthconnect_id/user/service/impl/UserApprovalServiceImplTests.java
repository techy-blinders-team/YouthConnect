package com.youthconnect.youthconnect_id.user.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.youthconnect.youthconnect_id.support.ServiceTestSupport;
import com.youthconnect.youthconnect_id.user.dto.PendingUserResponse;
import com.youthconnect.youthconnect_id.user.model.User;
import com.youthconnect.youthconnect_id.user.service.UserApprovalService;

class UserApprovalServiceImplTests extends ServiceTestSupport {

    @Autowired
    private UserApprovalService userApprovalService;

    @Test
    void listsOnlyPendingUsers() {
        createYouth("Ana", User.STATUS_PENDING);
        createYouth("Ben", User.STATUS_APPROVED);

        assertThat(userApprovalService.getPendingUsers()).extracting(PendingUserResponse::getFirstName)
                .containsExactly("Ana");
    }

    @Test
    void approvingActivatesTheAccountAndRecordsWhoDidIt() {
        User user = createYouth("Ana", User.STATUS_PENDING);

        assertThat(userApprovalService.approveUser(user.getUserId(), 7)).isTrue();

        User approved = userRepo.findById(user.getUserId()).orElseThrow();
        assertThat(approved.isActive()).isTrue();
        assertThat(approved.getStatus()).isEqualTo(User.STATUS_APPROVED);
        assertThat(approved.getApprovedBy()).isEqualTo(7);
        assertThat(approved.getApprovedAt()).isNotNull();
        verify(emailService).sendApprovalEmail("ana@test.local", "Ana");
    }

    @Test
    void approvesEvenWhenTheEmailFails() {
        User user = createYouth("Ana", User.STATUS_PENDING);
        doThrow(new RuntimeException("No connection")).when(emailService).sendApprovalEmail(any(), any());

        assertThat(userApprovalService.approveUser(user.getUserId(), 7)).isTrue();
    }

    @Test
    void rejectingKeepsTheReasonAndTheAccountInactive() {
        User user = createYouth("Ana", User.STATUS_PENDING);

        assertThat(userApprovalService.rejectUser(user.getUserId(), "Not a resident")).isTrue();

        User rejected = userRepo.findById(user.getUserId()).orElseThrow();
        assertThat(rejected.isActive()).isFalse();
        assertThat(rejected.getStatus()).isEqualTo(User.STATUS_REJECTED);
        assertThat(rejected.getRejectionReason()).isEqualTo("Not a resident");
        verify(emailService).sendRejectionEmail("ana@test.local", "Ana", "Not a resident");
    }

    @Test
    void reportsUnknownUsers() {
        assertThat(userApprovalService.approveUser(-1, 7)).isFalse();
        assertThat(userApprovalService.rejectUser(-1, "Reason")).isFalse();
    }
}
