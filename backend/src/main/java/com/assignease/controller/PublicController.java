package com.assignease.controller;

import com.assignease.dto.AppDTOs;
import com.assignease.service.QueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final QueryService queryService;

    @PostMapping("/query")
    public ResponseEntity<?> submitQuery(@Valid @RequestBody AppDTOs.QueryRequest request) {
        try {
            AppDTOs.QueryResponse response = queryService.submitQuery(request);
            return ResponseEntity.ok(Map.of(
                "message", "Query submitted! Login credentials sent to your email.",
                "queryId", response.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/contact")
    public ResponseEntity<?> contactMessage(@Valid @RequestBody AppDTOs.ContactMessage message) {
        // Save as query with generic subject
        AppDTOs.QueryRequest req = new AppDTOs.QueryRequest();
        req.setName(message.getName());
        req.setEmail(message.getEmail());
        req.setPhone(message.getPhone());
        req.setSubject("Contact Message");
        req.setMessage(message.getMessage());

        try {
            queryService.submitQuery(req);
            return ResponseEntity.ok(Map.of("message", "Message received! We'll get back to you soon."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "AssignEase API is running"));
    }
}
