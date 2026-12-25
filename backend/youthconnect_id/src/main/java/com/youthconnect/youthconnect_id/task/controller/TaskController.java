package com.youthconnect.youthconnect_id.task.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.youthconnect.youthconnect_id.task.dto.TaskEditRequest;
import com.youthconnect.youthconnect_id.task.dto.TaskHyperlinkRequest;
import com.youthconnect.youthconnect_id.task.dto.TaskRequest;
import com.youthconnect.youthconnect_id.task.dto.TaskResponse;
import com.youthconnect.youthconnect_id.task.enums.TaskStatus;
import com.youthconnect.youthconnect_id.task.service.TaskService;
import com.youthconnect.youthconnect_id.security.CurrentUser;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/sk/tasks")
public class TaskController {

    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    @Autowired
    private TaskService taskService;

    @Autowired
    private CurrentUser currentUser;

    @PostMapping
    @PreAuthorize("hasRole('SK_OFFICIAL')")
    public ResponseEntity<?> createTask(@RequestBody TaskRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(request, currentUser.getSkOfficialId()));
        } catch (Exception e) {
            log.error("Request failed: create task", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed: " + e.getMessage());
        }
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<?> editTask(@PathVariable int taskId,
            @RequestBody TaskEditRequest request) {
        try {
            return ResponseEntity.ok(taskService.editTask(taskId, request));
        } catch (Exception e) {
            log.error("Request failed: edit task", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<?> deleteTask(@PathVariable int taskId) {
        try {
            taskService.deleteTask(taskId);
            return ResponseEntity.ok("Task deleted successfully");
        } catch (Exception e) {
            log.error("Request failed: delete task", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllTasks() {
        try {
            List<TaskResponse> tasks = taskService.getAllTasks();
            return ResponseEntity.ok(tasks);
        } catch (Exception e) {
            log.error("Request failed: get all tasks", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed: " + e.getMessage());
        }
    }

    @PatchMapping("/{taskId}/status")
    public ResponseEntity<?> updateTaskStatus(@PathVariable int taskId,
            @RequestParam TaskStatus status) {
        try {
            return ResponseEntity.ok(taskService.updateTaskStatus(taskId, status));
        } catch (Exception e) {
            log.error("Request failed: update task status", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @PatchMapping("/{taskId}/hyperlink")
    public ResponseEntity<?> addHyperlink(@PathVariable int taskId,
            @RequestBody TaskHyperlinkRequest request) {
        try {
            return ResponseEntity.ok(taskService.addHyperlink(taskId, request));
        } catch (Exception e) {
            log.error("Request failed: add hyperlink", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }
}