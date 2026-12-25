package com.edupath.ai.controller.admin;

import com.edupath.ai.dto.admin.*;
import com.edupath.ai.security.SecurityUtils;
import com.edupath.ai.service.admin.CourseProfileAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/course-profiles")
@RequiredArgsConstructor
public class CourseProfileAdminController {

    private final CourseProfileAdminService adminService;

    @GetMapping
    public ResponseEntity<List<CourseProfileAdminDTO>> getAllProfiles() {
        return ResponseEntity.ok(adminService.getAllProfiles());
    }

    @GetMapping("/courses")
    public ResponseEntity<List<CourseSummaryDTO>> getAllCourses() {
        return ResponseEntity.ok(adminService.getAllCourses());
    }

    @GetMapping("/active")
    public ResponseEntity<List<CourseProfileAdminDTO>> getActiveProfiles() {
        return ResponseEntity.ok(adminService.getActiveProfiles());
    }

    @GetMapping("/review")
    public ResponseEntity<List<CourseProfileAdminDTO>> getReviewProfiles() {
        return ResponseEntity.ok(adminService.getReviewProfiles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseProfileAdminDTO> getProfile(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getProfile(id));
    }

    @GetMapping("/course/{courseId}/history")
    public ResponseEntity<List<CourseProfileAdminDTO>> getCourseHistory(@PathVariable Long courseId) {
        return ResponseEntity.ok(adminService.getCourseHistory(courseId));
    }

    @PostMapping
    public ResponseEntity<CourseProfileAdminDTO> createDraft(@Valid @RequestBody CourseProfileCreateRequest request) {
        String adminId = SecurityUtils.getCurrentUsername();
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createDraft(request, adminId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseProfileAdminDTO> updateDraft(
            @PathVariable Long id,
            @Valid @RequestBody CourseProfileUpdateRequest request) {
        String adminId = SecurityUtils.getCurrentUsername();
        return ResponseEntity.ok(adminService.updateDraft(id, request, adminId));
    }

    @PostMapping("/{id}/new-version")
    public ResponseEntity<CourseProfileAdminDTO> createNewVersion(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String adminId = SecurityUtils.getCurrentUsername();
        String version = body != null ? body.get("version") : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createNewVersion(id, version, adminId));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<CourseProfileAdminDTO> submitForReview(@PathVariable Long id) {
        String adminId = SecurityUtils.getCurrentUsername();
        return ResponseEntity.ok(adminService.submitForReview(id, adminId));
    }

    @PostMapping("/{id}/review")
    public ResponseEntity<CourseProfileAdminDTO> reviewProfile(
            @PathVariable Long id,
            @Valid @RequestBody CourseProfileReviewRequest request) {
        String adminId = SecurityUtils.getCurrentUsername();
        return ResponseEntity.ok(adminService.reviewProfile(id, request, adminId));
    }

    @PostMapping("/{id}/unlock-correction")
    public ResponseEntity<CourseProfileAdminDTO> unlockCorrection(@PathVariable Long id) {
        String adminId = SecurityUtils.getCurrentUsername();
        return ResponseEntity.ok(adminService.unlockCorrection(id, adminId));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<CourseProfileAdminDTO> activateProfile(@PathVariable Long id) {
        String adminId = SecurityUtils.getCurrentUsername();
        return ResponseEntity.ok(adminService.activateProfile(id, adminId));
    }

    @PostMapping("/{id}/archive")
    public ResponseEntity<CourseProfileAdminDTO> archiveProfile(@PathVariable Long id) {
        String adminId = SecurityUtils.getCurrentUsername();
        return ResponseEntity.ok(adminService.archiveProfile(id, adminId));
    }
}
