package com.youthconnect.youthconnect_id.notification.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.youthconnect.youthconnect_id.notification.service.NotificationService;
import com.youthconnect.youthconnect_id.support.ServiceTestSupport;
import com.youthconnect.youthconnect_id.user.model.User;

class NotificationServiceImplTests extends ServiceTestSupport {

    @Autowired
    private NotificationService notificationService;

    @Test
    void announcesEventsOnlyToApprovedYouths() {
        User approved = createYouth("Ana", User.STATUS_APPROVED);
        User pending = createYouth("Ben", User.STATUS_PENDING);

        notificationService.createNewEventNotification(1, "Clean-up drive");

        assertThat(notificationService.getUnreadNotificationCount(approved.getUserId())).isEqualTo(1);
        assertThat(notificationService.getUnreadNotificationCount(pending.getUserId())).isZero();
    }

    @Test
    void doesNotRepeatTheSameConcernUpdate() {
        User youth = createYouth("Ana", User.STATUS_APPROVED);

        notificationService.createConcernUpdateNotification(1, youth.getYouthId(), "OPEN", "Hello");
        notificationService.createConcernUpdateNotification(1, youth.getYouthId(), "OPEN", "Hello");

        assertThat(notificationService.getNotificationsByUserId(youth.getUserId())).hasSize(1);
    }

    @Test
    void marksOnlyTheNotificationsOfOneUserAsRead() {
        User ana = createYouth("Ana", User.STATUS_APPROVED);
        User ben = createYouth("Ben", User.STATUS_APPROVED);
        notificationService.createNewEventNotification(1, "First");
        notificationService.createNewEventNotification(2, "Second");

        notificationService.markAllAsRead(ana.getUserId());

        assertThat(notificationService.getUnreadNotificationsByUserId(ana.getUserId())).isEmpty();
        assertThat(notificationService.getNotificationsByUserId(ana.getUserId())).hasSize(2)
                .allSatisfy(notification -> assertThat(notification.getReadAt()).isNotNull());
        assertThat(notificationService.getUnreadNotificationCount(ben.getUserId())).isEqualTo(2);
    }
}
