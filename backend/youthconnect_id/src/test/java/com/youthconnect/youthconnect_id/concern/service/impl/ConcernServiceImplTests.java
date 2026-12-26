package com.youthconnect.youthconnect_id.concern.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.youthconnect.youthconnect_id.concern.dto.AdminConcernUpdateRequest;
import com.youthconnect.youthconnect_id.concern.dto.ConcernRequest;
import com.youthconnect.youthconnect_id.concern.dto.ConcernUpdateRequest;
import com.youthconnect.youthconnect_id.concern.dto.YouthConcernReplyRequest;
import com.youthconnect.youthconnect_id.concern.enums.ConcernStatus;
import com.youthconnect.youthconnect_id.concern.enums.ConcernType;
import com.youthconnect.youthconnect_id.concern.service.ConcernService;
import com.youthconnect.youthconnect_id.notification.service.NotificationService;
import com.youthconnect.youthconnect_id.support.ServiceTestSupport;
import com.youthconnect.youthconnect_id.user.model.User;

class ConcernServiceImplTests extends ServiceTestSupport {

    @Autowired
    private ConcernService concernService;

    @Autowired
    private NotificationService notificationService;

    private User youth;
    private int concernId;

    @BeforeEach
    void submitConcern() {
        youth = createYouth("Ana", User.STATUS_APPROVED);
        ConcernRequest request = new ConcernRequest();
        request.setYouthId(youth.getYouthId());
        request.setTypeOfConcern(ConcernType.COMMUNITY_CONCERN);
        request.setTitle("Lights");
        concernId = concernService.submitConcern(request).getConcernId();
    }

    @Test
    void opensNewConcerns() {
        assertThat(concernService.getOwnConcerns(youth.getYouthId())).singleElement().satisfies(concern -> {
            assertThat(concern.getStatus()).isEqualTo(ConcernStatus.OPEN);
            assertThat(concern.getYouthFirstName()).isEqualTo("Ana");
        });
    }

    @Test
    void anOfficialReplyChangesTheStatusAndNotifiesTheYouth() {
        concernService.addConcernUpdate(concernId, 1, officialReply(ConcernStatus.IN_PROGRESS));

        assertThat(concernService.getConcernById(concernId).getStatus()).isEqualTo(ConcernStatus.IN_PROGRESS);
        assertThat(notificationService.getNotificationsByUserId(youth.getUserId())).singleElement()
                .satisfies(notification -> {
                    assertThat(notification.getTitle()).isEqualTo("CONCERN UPDATE: IN PROGRESS");
                    assertThat(notification.getMessage()).isEqualTo("On it");
                });
    }

    @Test
    void onlyOpenConcernsCanBeEditedOrCancelled() {
        concernService.updateConcernStatus(concernId, ConcernStatus.IN_PROGRESS);

        assertThatThrownBy(() -> concernService.editConcern(concernId, new ConcernUpdateRequest()))
                .hasMessageContaining("Cannot edit");
        assertThatThrownBy(() -> concernService.cancelConcern(concernId)).hasMessageContaining("Only OPEN");
    }

    @Test
    void closedConcernsTakeNoMoreReplies() {
        concernService.cancelConcern(concernId);

        YouthConcernReplyRequest reply = new YouthConcernReplyRequest();
        reply.setYouthId(youth.getYouthId());
        reply.setUpdateText("Hello");

        assertThatThrownBy(() -> concernService.addYouthReply(concernId, reply)).hasMessageContaining("Closed");
        assertThatThrownBy(() -> concernService.addConcernUpdate(concernId, 1, officialReply(ConcernStatus.OPEN)))
                .hasMessageContaining("Closed");
    }

    @Test
    void deletingAConcernDeletesItsNotifications() {
        concernService.addConcernUpdate(concernId, 1, officialReply(null));
        concernService.deleteConcern(concernId);

        assertThat(notificationService.getNotificationsByUserId(youth.getUserId())).isEmpty();
    }

    private AdminConcernUpdateRequest officialReply(ConcernStatus status) {
        AdminConcernUpdateRequest request = new AdminConcernUpdateRequest();
        request.setUpdateText(" On it ");
        request.setStatus(status);
        return request;
    }
}
