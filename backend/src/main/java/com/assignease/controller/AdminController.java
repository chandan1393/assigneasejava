package com.assignease.controller;

import com.assignease.dto.AppDTOs;
import com.assignease.service.AssignmentService;
import com.assignease.service.QueryService;
import com.assignease.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AssignmentService assignmentService;
    private final QueryService queryService;
    private final UserService userService;

    // ─── Dashboard ──────────────────────────────────────────────────────────
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok(assignmentService.getAdminStats());
    }

    // ─── Users ──────────────────────────────────────────────────────────────
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/students")
    public ResponseEntity<?> getAllStudents() {
        return ResponseEntity.ok(userService.getAllStudents());
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@Valid @RequestBody AppDTOs.UserCreateRequest request) {
        try {
            return ResponseEntity.ok(userService.createUser(request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id,
                                        @RequestBody AppDTOs.UserCreateRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @PatchMapping("/users/{id}/toggle-status")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long id) {
        userService.toggleUserStatus(id);
        return ResponseEntity.ok(Map.of("message", "User status updated"));
    }

    // ─── Assignments ─────────────────────────────────────────────────────────
    @GetMapping("/assignments")
    public ResponseEntity<?> getAllAssignments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(assignmentService.getAllAssignments(
            PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    @GetMapping("/assignments/{id}")
    public ResponseEntity<?> getAssignment(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.getAssignmentById(id));
    }

    @PutMapping("/assignments/{id}/status")
    public ResponseEntity<?> updateAssignmentStatus(
            @PathVariable Long id,
            @RequestBody AppDTOs.UpdateAssignmentStatusRequest request) {
        try {
            return ResponseEntity.ok(assignmentService.updateStatus(id, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/assignments/{id}/upload-solution")
    public ResponseEntity<?> uploadSolution(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.ok(assignmentService.uploadSolution(id, file));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ─── Queries ─────────────────────────────────────────────────────────────
    @GetMapping("/queries")
    public ResponseEntity<?> getAllQueries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(queryService.getAllQueries(
            PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    @PostMapping("/queries/{id}/reply")
    public ResponseEntity<?> replyToQuery(@PathVariable Long id,
                                          @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(queryService.replyToQuery(id, body.get("reply")));
    }

    @PatchMapping("/queries/{id}/status")
    public ResponseEntity<?> updateQueryStatus(@PathVariable Long id,
                                               @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(queryService.updateStatus(id, body.get("status")));
    }
}
