package com.assignease.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendWelcomeEmail(String toEmail, String name, String tempPassword) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Welcome to AssignEase – Your Account is Ready!");
            message.setText(
                "Dear " + name + ",\n\n" +
                "Welcome to AssignEase! Your account has been created.\n\n" +
                "Login Details:\n" +
                "Email: " + toEmail + "\n" +
                "Temporary Password: " + tempPassword + "\n\n" +
                "Please login and change your password immediately.\n" +
                "Login at: http://localhost:4200/login\n\n" +
                "Best regards,\nAssignEase Team"
            );
            mailSender.send(message);
            log.info("Welcome email sent to {}:{}", toEmail,tempPassword);
        } catch (Exception e) {
            log.error("Failed to send welcome email to {}: {}", toEmail, e.getMessage());
        }
    }

    public void sendQueryConfirmation(String toEmail, String name, Long queryId) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Query Received – AssignEase (#" + queryId + ")");
            message.setText(
                "Dear " + name + ",\n\n" +
                "We have received your query (ID: #" + queryId + ").\n" +
                "Our team will get back to you within 24 hours.\n\n" +
                "An account has been created for you. Please check your inbox for login credentials.\n\n" +
                "Best regards,\nAssignEase Team"
            );
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send query confirmation: {}", e.getMessage());
        }
    }

    public void sendAssignmentStatusUpdate(String toEmail, String name, String assignmentTitle, String status) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Assignment Update – " + assignmentTitle);
            message.setText(
                "Dear " + name + ",\n\n" +
                "Your assignment '" + assignmentTitle + "' has been updated.\n" +
                "Current Status: " + status + "\n\n" +
                "Login to your dashboard to view details.\n" +
                "http://localhost:4200/dashboard\n\n" +
                "Best regards,\nAssignEase Team"
            );
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send assignment update email: {}", e.getMessage());
        }
    }

    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Password Reset – AssignEase");
            message.setText(
                "Dear User,\n\n" +
                "You requested a password reset. Use the link below:\n\n" +
                "http://localhost:4200/reset-password?token=" + resetToken + "\n\n" +
                "This link expires in 1 hour. If you didn't request this, ignore this email.\n\n" +
                "Best regards,\nAssignEase Team"
            );
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send password reset email: {}", e.getMessage());
        }
    }
}
