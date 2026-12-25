package com.youthconnect.youthconnect_id.event.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.youthconnect.youthconnect_id.event.dto.AttendanceResponse;
import com.youthconnect.youthconnect_id.event.dto.EventResponse;
import com.youthconnect.youthconnect_id.event.dto.RsvpRequest;
import com.youthconnect.youthconnect_id.event.service.EventService;
import com.youthconnect.youthconnect_id.ratelimit.RateLimit;
import com.youthconnect.youthconnect_id.ratelimit.RateLimitType;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private static final Logger log = LoggerFactory.getLogger(EventController.class);

    @Autowired
    private EventService eventService;

    @GetMapping
    @RateLimit(type = RateLimitType.GENERAL_API, useIpAddress = false)
    public ResponseEntity<?> getAllEvents() {
        try {
            List<EventResponse> events = eventService.getAllEvents();
            return ResponseEntity.ok(events);
        } catch (Exception e) {
            log.error("Request failed: get all events", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed: " + e.getMessage());
        }
    }

    @GetMapping("/{eventId}")
    @RateLimit(type = RateLimitType.GENERAL_API, useIpAddress = false)
    public ResponseEntity<?> getEventById(@PathVariable int eventId) {
        try {
            return ResponseEntity.ok(eventService.getEventById(eventId));
        } catch (Exception e) {
            log.error("Request failed: get event by id", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Failed: " + e.getMessage());
        }
    }

    @PostMapping("/rsvp")
    @RateLimit(type = RateLimitType.RSVP_EVENT, useIpAddress = false)
    @PreAuthorize("@access.isUser(#request.userId)")
    public ResponseEntity<?> rsvpEvent(@RequestBody RsvpRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(eventService.rsvpEvent(request));
        } catch (Exception e) {
            log.error("Request failed: RSVP event", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/{eventId}/rsvp/{userId}")
    @RateLimit(type = RateLimitType.GENERAL_API, useIpAddress = false)
    @PreAuthorize("@access.isUser(#userId)")
    public ResponseEntity<?> cancelRsvp(@PathVariable int eventId,
            @PathVariable int userId) {
        try {
            eventService.cancelRsvp(eventId, userId);
            return ResponseEntity.ok("RSVP cancelled successfully");
        } catch (Exception e) {
            log.error("Request failed: cancel RSVP", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @GetMapping("/rsvp/user/{userId}")
    @RateLimit(type = RateLimitType.GENERAL_API, useIpAddress = false)
    @PreAuthorize("@access.isUser(#userId)")
    public ResponseEntity<?> getOwnRsvps(@PathVariable int userId) {
        try {
            List<AttendanceResponse> rsvps = eventService.getOwnRsvps(userId);
            return ResponseEntity.ok(rsvps);
        } catch (Exception e) {
            log.error("Request failed: get own RSVPs", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed: " + e.getMessage());
        }
    }
}