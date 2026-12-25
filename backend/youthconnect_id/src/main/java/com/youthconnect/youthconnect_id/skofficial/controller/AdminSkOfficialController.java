package com.youthconnect.youthconnect_id.skofficial.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.youthconnect.youthconnect_id.skofficial.dto.AdminSkOfficialRequest;
import com.youthconnect.youthconnect_id.skofficial.service.SkOfficialService;

@RestController
@RequestMapping("/api/administrator/sk-officials")
public class AdminSkOfficialController {

    private static final Logger log = LoggerFactory.getLogger(AdminSkOfficialController.class);

    @Autowired
    private SkOfficialService skOfficialService;

    @GetMapping
    public ResponseEntity<?> getAllSkOfficials() {
        try {
            return ResponseEntity.ok(skOfficialService.getAllSkOfficials());
        } catch (Exception e) {
            log.error("Request failed: get all SK officials", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed: " + e.getMessage());
        }
    }

    @GetMapping("/{adminId}")
    public ResponseEntity<?> getSkOfficialById(@PathVariable int adminId) {
        try {
            return ResponseEntity.ok(skOfficialService.getSkOfficialById(adminId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Failed: " + e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createSkOfficial(@RequestBody AdminSkOfficialRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(skOfficialService.createSkOfficial(request));
        } catch (Exception e) {
            log.error("Request failed: create SK official", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @PutMapping("/{adminId}")
    public ResponseEntity<?> updateSkOfficial(@PathVariable int adminId,
            @RequestBody AdminSkOfficialRequest request) {
        try {
            return ResponseEntity.ok(skOfficialService.updateSkOfficial(adminId, request));
        } catch (Exception e) {
            log.error("Request failed: update SK official", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/{adminId}")
    public ResponseEntity<?> deleteSkOfficial(@PathVariable int adminId) {
        try {
            skOfficialService.deleteSkOfficial(adminId);
            return ResponseEntity.ok("SK Official deleted successfully");
        } catch (Exception e) {
            log.error("Request failed: delete SK official", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed: " + e.getMessage());
        }
    }

    @PutMapping("/{adminId}/deactivate")
    public ResponseEntity<?> deactivateSkOfficial(@PathVariable int adminId) {
        try {
            return ResponseEntity.ok(skOfficialService.deactivateSkOfficial(adminId));
        } catch (Exception e) {
            log.error("Request failed: deactivate SK official", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @PutMapping("/{adminId}/activate")
    public ResponseEntity<?> activateSkOfficial(@PathVariable int adminId) {
        try {
            return ResponseEntity.ok(skOfficialService.activateSkOfficial(adminId));
        } catch (Exception e) {
            log.error("Request failed: activate SK official", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }
}