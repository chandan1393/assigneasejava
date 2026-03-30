package com.assignease.controller;

import com.assignease.dto.AppDTOs;
import com.assignease.entity.Notification;
import com.assignease.entity.User;
import com.assignease.repository.NotificationRepository;
import com.assignease.repository.UserRepository;
import com.assignease.service.AssignmentService;
import com.assignease.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final AssignmentService assignmentService;
    private final UserService userService;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(userService.getProfile(userDetails.getUsername()));
    }

    @GetMapping("/assignments")
    public ResponseEntity<?> getMyAssignments(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(assignmentService.getStudentAssignments(
            userDetails.getUsername(),
            PageRequest.of(page, size, Sort.by("createdAt").descending())
        ));
    }

    @PostMapping("/assignments")
    public ResponseEntity<?> createAssignment(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AppDTOs.AssignmentRequest request) {
        try {
            return ResponseEntity.ok(assignmentService.createAssignment(request, userDetails.getUsername()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/assignments/{id}")
    public ResponseEntity<?> getAssignment(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.getAssignmentById(id));
    }

    @GetMapping("/notifications")
    public ResponseEntity<?> getNotifications(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        List<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(user);
        return ResponseEntity.ok(notifications);
    }

    @PostMapping("/notifications/read-all")
    public ResponseEntity<?> markAllRead(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        notificationRepository.markAllAsReadForUser(user);
        return ResponseEntity.ok(Map.of("message", "All notifications marked as read"));
    }

    @GetMapping("/notifications/unread-count")
    public ResponseEntity<?> unreadCount(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        return ResponseEntity.ok(Map.of("count", notificationRepository.countByUserAndReadFalse(user)));
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<?> getDashboardStats(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        Map<String, Object> stats = Map.of(
            "totalAssignments", assignmentService.getStudentAssignments(
                userDetails.getUsername(), PageRequest.of(0, 1)).getTotalElements(),
            "unreadNotifications", notificationRepository.countByUserAndReadFalse(user)
        );
        return ResponseEntity.ok(stats);
    }
}
