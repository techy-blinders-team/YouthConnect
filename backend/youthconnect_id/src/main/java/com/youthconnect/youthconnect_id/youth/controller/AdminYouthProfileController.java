package com.youthconnect.youthconnect_id.youth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.youthconnect.youthconnect_id.youth.dto.AdminYouthProfileUpdateRequest;
import com.youthconnect.youthconnect_id.youth.service.YouthProfileService;

@RestController
@RequestMapping("/api/administrator/youth-profiles")
public class AdminYouthProfileController {

    private static final Logger log = LoggerFactory.getLogger(AdminYouthProfileController.class);

    @Autowired
    private YouthProfileService youthProfileService;

    @GetMapping
    public ResponseEntity<?> getAllYouthProfiles() {
        try {
            return ResponseEntity.ok(youthProfileService.getAllYouthProfiles());
        } catch (Exception e) {
            log.error("Request failed: get all youth profiles", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed: " + e.getMessage());
        }
    }

    @GetMapping("/{youthId}")
    public ResponseEntity<?> getYouthProfileById(@PathVariable int youthId) {
        try {
            return ResponseEntity.ok(youthProfileService.getYouthProfileById(youthId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Failed: " + e.getMessage());
        }
    }

    @PutMapping("/{youthId}")
    public ResponseEntity<?> updateYouthProfile(@PathVariable int youthId,
            @RequestBody AdminYouthProfileUpdateRequest request) {
        try {
            return ResponseEntity.ok(youthProfileService.updateYouthProfile(youthId, request));
        } catch (Exception e) {
            log.error("Request failed: update youth profile", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @PutMapping("/{youthId}/deactivate")
    public ResponseEntity<?> deactivateYouthProfile(@PathVariable int youthId) {
        try {
            return ResponseEntity.ok(youthProfileService.deactivateYouthProfile(youthId));
        } catch (Exception e) {
            log.error("Request failed: deactivate youth profile", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/{youthId}")
    public ResponseEntity<?> deleteYouthProfile(@PathVariable int youthId) {
        try {
            youthProfileService.deleteYouthProfile(youthId);
            return ResponseEntity.ok("Youth profile deleted successfully");
        } catch (Exception e) {
            log.error("Request failed: delete youth profile", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed: " + e.getMessage());
        }
    }
}