package com.youthconnect.youthconnect_id.event.service;

import java.util.List;

import com.youthconnect.youthconnect_id.event.dto.AttendanceResponse;
import com.youthconnect.youthconnect_id.event.dto.EventRequest;
import com.youthconnect.youthconnect_id.event.dto.EventResponse;
import com.youthconnect.youthconnect_id.event.dto.MarkAttendanceRequest;
import com.youthconnect.youthconnect_id.event.dto.RsvpRequest;
import com.youthconnect.youthconnect_id.event.dto.UpdateAttendanceStatusRequest;

public interface EventService {
    EventResponse createEvent(EventRequest request, Integer skOfficialId);
    EventResponse editEvent(int eventId, EventRequest request);
    void deleteEvent(int eventId);
    List<EventResponse> getAllEvents();
    AttendanceResponse markAttendance(int eventId, MarkAttendanceRequest request);

    EventResponse getEventById(int eventId);
    AttendanceResponse rsvpEvent(RsvpRequest request);
    void cancelRsvp(int eventId, int userId);
    List<AttendanceResponse> getOwnRsvps(int userId);
    List<AttendanceResponse> getEventRsvps(int eventId);
    AttendanceResponse updateAttendanceStatus(int eventId, int attendanceId, UpdateAttendanceStatusRequest request);
}