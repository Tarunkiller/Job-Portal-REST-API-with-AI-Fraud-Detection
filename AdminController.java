package com.hexagon.jobportal.controller;

import com.hexagon.jobportal.dto.AdminOverrideRequest;
import com.hexagon.jobportal.dto.JobVerificationResponse;
import com.hexagon.jobportal.dto.UserResponse;
import com.hexagon.jobportal.dto.VerificationStatsResponse;
import com.hexagon.jobportal.service.JobVerificationService;
import com.hexagon.jobportal.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final JobVerificationService verificationService;
    private final UserService userService;

    @GetMapping("/verifications/flagged")
    public ResponseEntity<List<JobVerificationResponse>> getFlaggedJobs() {
        return ResponseEntity.ok(verificationService.getFlaggedJobs());
    }

    @PatchMapping("/verifications/{jobId}/override")
    public ResponseEntity<JobVerificationResponse> override(
        @PathVariable Long jobId,
        @RequestBody @Valid AdminOverrideRequest request) {
        return ResponseEntity.ok(verificationService.adminOverride(jobId, request));
    }

    @GetMapping("/verifications/stats")
    public ResponseEntity<VerificationStatsResponse> getStats() {
        return ResponseEntity.ok(verificationService.getVerificationStats());
    }

    @GetMapping("/users")
    public ResponseEntity<Page<UserResponse>> getAllUsers(Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    @PatchMapping("/users/{id}/ban")
    public ResponseEntity<Void> banUser(@PathVariable Long id) {
        userService.banUser(id);
        return ResponseEntity.noContent().build();
    }
}
