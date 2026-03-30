package com.assignease.controller;

import com.assignease.service.WriterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class WriterController {

    private final WriterService writerService;

    // ── Admin endpoints
    @GetMapping("/api/admin/writers")
    public ResponseEntity<?> getAllWriters() {
        return ResponseEntity.ok(writerService.getAllWriters());
    }

    @GetMapping("/api/admin/writers/available")
    public ResponseEntity<?> getAvailableWriters() {
        return ResponseEntity.ok(writerService.getAvailableWriters());
    }

    @PostMapping("/api/admin/writers")
    public ResponseEntity<?> createWriter(@RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(writerService.createWriter(
                    body.get("fullName"), body.get("email"),
                    body.get("phone"), body.get("bio"), body.get("expertise")
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/api/admin/assignments/{id}/assign-writer")
    public ResponseEntity<?> assignWriter(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        try {
            writerService.assignWriterToAssignment(id, body.get("writerUserId"));
            return ResponseEntity.ok(Map.of("message", "Writer assigned successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ── Writer endpoints
    @GetMapping("/api/writer/assignments")
    public ResponseEntity<?> getMyAssignments(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(writerService.getWriterAssignments(userDetails.getUsername()));
    }

    @PostMapping("/api/writer/assignments/{id}/complete")
    public ResponseEntity<?> markComplete(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            writerService.markAssignmentComplete(id, userDetails.getUsername());
            return ResponseEntity.ok(Map.of("message", "Assignment marked as completed"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
