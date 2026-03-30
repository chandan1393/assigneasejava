package com.assignease.service;

import com.assignease.dto.AppDTOs;
import com.assignease.entity.Assignment;
import com.assignease.entity.Notification;
import com.assignease.entity.User;
import com.assignease.repository.AssignmentRepository;
import com.assignease.repository.NotificationRepository;
import com.assignease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    private final String uploadDir = "uploads/assignments/";

    public AppDTOs.AssignmentResponse createAssignment(AppDTOs.AssignmentRequest request, String studentEmail) {
        User student = userRepository.findByEmail(studentEmail)
            .orElseThrow(() -> new RuntimeException("Student not found"));

        Assignment assignment = Assignment.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .subject(request.getSubject())
            .level(request.getLevel())
            .pages(request.getPages())
            .wordCount(request.getWordCount())
            .deadline(request.getDeadline())
            .studentNotes(request.getStudentNotes())
            .status(Assignment.AssignmentStatus.PENDING)
            .student(student)
            .build();

        assignment = assignmentRepository.save(assignment);

        // Notify admins
        notifyAdmins("New Assignment Submitted",
            "Student " + student.getFullName() + " submitted: " + request.getTitle(), assignment.getId());

        return mapToResponse(assignment);
    }

    public Page<AppDTOs.AssignmentResponse> getStudentAssignments(String email, Pageable pageable) {
        User student = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        return assignmentRepository.findByStudent(student, pageable).map(this::mapToResponse);
    }

    public Page<AppDTOs.AssignmentResponse> getAllAssignments(Pageable pageable) {
        return assignmentRepository.findAllOrderByCreatedAtDesc(pageable).map(this::mapToResponse);
    }

    public AppDTOs.AssignmentResponse getAssignmentById(Long id) {
        return mapToResponse(assignmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Assignment not found")));
    }

    public AppDTOs.AssignmentResponse updateStatus(Long id, AppDTOs.UpdateAssignmentStatusRequest request) {
        Assignment assignment = assignmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Assignment not found"));

        assignment.setStatus(Assignment.AssignmentStatus.valueOf(request.getStatus()));
        if (request.getAdminNotes() != null) assignment.setAdminNotes(request.getAdminNotes());
        if (request.getPrice() != null) assignment.setPrice(request.getPrice());

        if (assignment.getStatus() == Assignment.AssignmentStatus.COMPLETED ||
            assignment.getStatus() == Assignment.AssignmentStatus.DELIVERED) {
            assignment.setCompletedAt(LocalDateTime.now());
        }

        assignment = assignmentRepository.save(assignment);

        // Notify student
        createNotification(assignment.getStudent(),
            "Assignment Status Updated",
            "Your assignment '" + assignment.getTitle() + "' status: " + request.getStatus(),
            Notification.NotificationType.ASSIGNMENT_UPDATED, id);

        emailService.sendAssignmentStatusUpdate(
            assignment.getStudent().getEmail(),
            assignment.getStudent().getFullName(),
            assignment.getTitle(),
            request.getStatus()
        );

        return mapToResponse(assignment);
    }

    public AppDTOs.AssignmentResponse uploadSolution(Long id, MultipartFile file) throws IOException {
        Assignment assignment = assignmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Assignment not found"));

        Path dir = Paths.get(uploadDir);
        if (!Files.exists(dir)) Files.createDirectories(dir);

        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = dir.resolve(filename);
        Files.write(filePath, file.getBytes());

        assignment.setFilePath(uploadDir + filename);
        assignment.setStatus(Assignment.AssignmentStatus.DELIVERED);
        assignment.setCompletedAt(LocalDateTime.now());
        assignment = assignmentRepository.save(assignment);

        createNotification(assignment.getStudent(),
            "Assignment Delivered",
            "Your assignment '" + assignment.getTitle() + "' has been delivered!",
            Notification.NotificationType.ASSIGNMENT_COMPLETED, id);

        return mapToResponse(assignment);
    }

    public AppDTOs.DashboardStats getAdminStats() {
        AppDTOs.DashboardStats stats = new AppDTOs.DashboardStats();
        stats.setTotalAssignments(assignmentRepository.count());
        stats.setPendingAssignments(assignmentRepository.countByStatus(Assignment.AssignmentStatus.PENDING));
        stats.setCompletedAssignments(assignmentRepository.countByStatus(Assignment.AssignmentStatus.COMPLETED));
        stats.setInProgressAssignments(assignmentRepository.countByStatus(Assignment.AssignmentStatus.IN_PROGRESS));
        stats.setTotalStudents(userRepository.countByRole(User.Role.ROLE_STUDENT));
        return stats;
    }

    private void notifyAdmins(String title, String message, Long refId) {
        userRepository.findAll().stream()
            .filter(u -> u.getRole() == User.Role.ROLE_ADMIN)
            .forEach(admin -> createNotification(admin, title, message,
                Notification.NotificationType.ASSIGNMENT_CREATED, refId));
    }

    private void createNotification(User user, String title, String message,
                                    Notification.NotificationType type, Long refId) {
        Notification n = Notification.builder()
            .user(user).title(title).message(message).type(type).referenceId(refId).build();
        notificationRepository.save(n);
    }

    private AppDTOs.AssignmentResponse mapToResponse(Assignment a) {
        AppDTOs.AssignmentResponse r = new AppDTOs.AssignmentResponse();
        r.setId(a.getId());
        r.setTitle(a.getTitle());
        r.setDescription(a.getDescription());
        r.setSubject(a.getSubject());
        r.setLevel(a.getLevel());
        r.setPages(a.getPages());
        r.setWordCount(a.getWordCount());
        r.setDeadline(a.getDeadline());
        r.setStatus(a.getStatus().name());
        r.setPrice(a.getPrice());
        r.setFilePath(a.getFilePath());
        r.setAdminNotes(a.getAdminNotes());
        r.setStudentNotes(a.getStudentNotes());
        r.setCreatedAt(a.getCreatedAt());
        r.setUpdatedAt(a.getUpdatedAt());
        r.setCompletedAt(a.getCompletedAt());
        if (a.getStudent() != null) {
            r.setStudentName(a.getStudent().getFullName());
            r.setStudentEmail(a.getStudent().getEmail());
        }
        if (a.getAssignedWriter() != null) {
            r.setAssignedWriterName(a.getAssignedWriter().getFullName());
        }
        return r;
    }
}
