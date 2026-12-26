package com.youthconnect.youthconnect_id.event.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.youthconnect.youthconnect_id.event.dto.AttendanceResponse;
import com.youthconnect.youthconnect_id.event.dto.EventRequest;
import com.youthconnect.youthconnect_id.event.dto.RsvpRequest;
import com.youthconnect.youthconnect_id.event.dto.UpdateAttendanceStatusRequest;
import com.youthconnect.youthconnect_id.event.service.EventService;
import com.youthconnect.youthconnect_id.notification.dto.NotificationResponse;
import com.youthconnect.youthconnect_id.notification.service.NotificationService;
import com.youthconnect.youthconnect_id.support.ServiceTestSupport;
import com.youthconnect.youthconnect_id.user.model.User;

class EventServiceImplTests extends ServiceTestSupport {

    @Autowired
    private EventService eventService;

    @Autowired
    private NotificationService notificationService;

    private User ana;
    private User ben;
    private int eventId;

    @BeforeEach
    void createEvent() {
        ana = createYouth("Ana", User.STATUS_APPROVED);
        ben = createYouth("Ben", User.STATUS_APPROVED);
        eventId = eventService.createEvent(request(null), 1).getEventId();
    }

    @Test
    void newEventsAreUpcomingAndAnnounced() {
        assertThat(eventService.getEventById(eventId).getStatus()).isEqualTo("Upcoming");
        assertThat(titles(ana)).containsExactly("New Event Posted");
        assertThat(titles(ben)).containsExactly("New Event Posted");
    }

    @Test
    void aYouthCanJoinOnlyOnce() {
        assertThat(join(ana).getApprovalStatus()).isEqualTo("pending");

        assertThatThrownBy(() -> join(ana)).hasMessageContaining("Already RSVP'd");
        assertThat(eventService.getEventById(eventId).getRsvpCount()).isEqualTo(1);
    }

    @Test
    void statusChangesReachOnlyApprovedAttendees() {
        decide(join(ana), "approved", null);
        decide(join(ben), "rejected", "Full");

        eventService.editEvent(eventId, request("Cancelled"));

        assertThat(titles(ana)).contains("EVENT JOIN REQUEST APPROVED", "Event Status Changed");
        assertThat(titles(ben)).contains("EVENT JOIN REQUEST REJECTED").doesNotContain("Event Status Changed");
        verify(emailService).sendAttendeeRejectionEmail(eq("ben@test.local"), eq("Ben"), any(), eq("Full"));
    }

    @Test
    void approvingClearsAnEarlierRejectionReason() {
        AttendanceResponse attendance = join(ana);

        assertThat(decide(attendance, "rejected", "Full").getRejectionReason()).isEqualTo("Full");
        assertThat(decide(attendance, "approved", null).getRejectionReason()).isNull();
        assertThatThrownBy(() -> decide(attendance, "maybe", null)).hasMessageContaining("Invalid approval status");
    }

    private AttendanceResponse join(User user) {
        RsvpRequest request = new RsvpRequest();
        request.setEventId(eventId);
        request.setUserId(user.getUserId());
        return eventService.rsvpEvent(request);
    }

    private AttendanceResponse decide(AttendanceResponse attendance, String status, String reason) {
        UpdateAttendanceStatusRequest request = new UpdateAttendanceStatusRequest();
        request.setApprovalStatus(status);
        request.setRejectionReason(reason);
        return eventService.updateAttendanceStatus(eventId, attendance.getAttendanceId(), request);
    }

    private List<String> titles(User user) {
        return notificationService.getNotificationsByUserId(user.getUserId()).stream()
                .map(NotificationResponse::getTitle).toList();
    }

    private EventRequest request(String status) {
        EventRequest request = new EventRequest();
        request.setTitle("Clean-up drive");
        request.setStatus(status);
        return request;
    }
}
