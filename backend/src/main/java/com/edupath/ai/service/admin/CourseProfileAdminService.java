package com.edupath.ai.service.admin;

import com.edupath.ai.dto.admin.*;
import com.edupath.ai.entity.course.*;
import com.edupath.ai.exception.ResourceNotFoundException;
import com.edupath.ai.repository.course.CourseProfileRepository;
import com.edupath.ai.repository.course.CourseRepository;
import com.edupath.ai.service.course.CourseProfileValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CourseProfileAdminService {

    private final CourseProfileRepository courseProfileRepository;
    private final CourseRepository courseRepository;
    private final CourseProfileValidator courseProfileValidator;

    @Transactional(readOnly = true)
    public List<CourseProfileAdminDTO> getAllProfiles() {
        return courseProfileRepository.findAll().stream()
                .map(this::toAdminDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseSummaryDTO> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(c -> CourseSummaryDTO.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .category(c.getCategory())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseProfileAdminDTO getProfile(Long id) {
        return toAdminDTO(findProfileOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<CourseProfileAdminDTO> getCourseHistory(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new IllegalArgumentException("Course not found: " + courseId);
        }
        return courseProfileRepository.findByCourseId(courseId).stream()
                .map(this::toAdminDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseProfileAdminDTO> getActiveProfiles() {
        return courseProfileRepository.findByStatus(CourseProfileStatus.ACTIVE).stream()
                .map(this::toAdminDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseProfileAdminDTO> getReviewProfiles() {
        return courseProfileRepository.findByStatus(CourseProfileStatus.REVIEW).stream()
                .map(this::toAdminDTO)
                .toList();
    }

    @Transactional
    public CourseProfileAdminDTO createDraft(CourseProfileCreateRequest request, String adminId) {
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + request.getCourseId()));

        if (courseProfileRepository.findByCourseIdAndVersion(course.getId(), request.getVersion()).isPresent()) {
            throw new IllegalStateException("CourseProfile version already exists for course: " + request.getVersion());
        }

        ProvenanceMetadata metadata = ProvenanceMetadata.builder()
                .primaryReviewerId(null)
                .secondaryReviewerId(null)
                .evidenceMatrixReferences(new ArrayList<>())
                .previousReviews(new ArrayList<>())
                .build();

        CourseProfile profile = CourseProfile.builder()
                .course(course)
                .version(request.getVersion())
                .status(CourseProfileStatus.DRAFT)
                .source(request.getSource())
                .build();
        profile.setProvenanceMetadata(metadata);

        return toAdminDTO(courseProfileRepository.save(profile));
    }

    @Transactional
    public CourseProfileAdminDTO updateDraft(Long id, CourseProfileUpdateRequest request, String adminId) {
        CourseProfile profile = findProfileOrThrow(id);
        if (profile.getStatus() != CourseProfileStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT profiles can be updated.");
        }
        if (request.getInterestWeights() != null) {
            profile.setInterestWeights(request.getInterestWeights());
        }
        if (request.getAptitudeWeights() != null) {
            profile.setAptitudeWeights(request.getAptitudeWeights());
        }
        if (request.getRiasecWeights() != null) {
            profile.setRiasecWeights(request.getRiasecWeights());
        }
        if (request.getStudyWeights() != null) {
            profile.setStudyWeights(request.getStudyWeights());
        }
        if (request.getSituationalWeights() != null) {
            profile.setSituationalWeights(request.getSituationalWeights());
        }
        return toAdminDTO(courseProfileRepository.save(profile));
    }

    @Transactional
    public CourseProfileAdminDTO submitForReview(Long id, String adminId) {
        CourseProfile profile = findProfileOrThrow(id);
        if (profile.getStatus() != CourseProfileStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT profiles can be submitted for review.");
        }
        courseProfileValidator.validate(profile);

        ProvenanceMetadata metadata = getOrInitMetadata(profile);
        metadata.setValidatedAt(LocalDateTime.now());
        profile.setProvenanceMetadata(metadata);
        profile.setStatus(CourseProfileStatus.REVIEW);

        return toAdminDTO(courseProfileRepository.save(profile));
    }

    @Transactional
    public CourseProfileAdminDTO reviewProfile(Long id, CourseProfileReviewRequest request, String adminId) {
        CourseProfile profile = findProfileOrThrow(id);
        if (profile.getStatus() != CourseProfileStatus.REVIEW) {
            throw new IllegalStateException("Only REVIEW profiles can be reviewed.");
        }
        if (request.getEvidenceMatrixReferences() == null || request.getEvidenceMatrixReferences().isEmpty()
                || request.getRelevanceJustifications() == null || request.getRelevanceJustifications().isBlank()
                || request.getDecision() == null) {
            throw new IllegalArgumentException("Review evidence, rationale, and decision are required.");
        }

        ProvenanceMetadata metadata = getOrInitMetadata(profile);
        if (metadata.getPrimaryReviewerId() == null || metadata.getPrimaryReviewerId().isBlank()) {
            metadata.setPrimaryReviewerId(adminId);
        } else if (!metadata.getPrimaryReviewerId().equals(adminId)) {
            metadata.setSecondaryReviewerId(adminId);
        }
        metadata.setEvidenceMatrixReferences(new ArrayList<>(request.getEvidenceMatrixReferences()));
        metadata.setRelevanceJustifications(request.getRelevanceJustifications());
        metadata.setReviewDecision(request.getDecision());
        metadata.setReviewedAt(LocalDateTime.now());

        profile.setProvenanceMetadata(metadata);
        return toAdminDTO(courseProfileRepository.save(profile));
    }

    @Transactional
    public CourseProfileAdminDTO unlockCorrection(Long id, String adminId) {
        CourseProfile profile = findProfileOrThrow(id);
        if (profile.getStatus() != CourseProfileStatus.REVIEW) {
            throw new IllegalStateException("Only REVIEW profiles can be unlocked for correction.");
        }
        ProvenanceMetadata metadata = getOrInitMetadata(profile);
        if (metadata.getReviewDecision() != ReviewDecision.REJECTED) {
            throw new IllegalStateException("Only REJECTED profiles can be unlocked for correction.");
        }

        PreviousReviewRecord historyRecord = PreviousReviewRecord.builder()
                .reviewDecision(metadata.getReviewDecision())
                .primaryReviewerId(metadata.getPrimaryReviewerId())
                .secondaryReviewerId(metadata.getSecondaryReviewerId())
                .evidenceMatrixReferences(metadata.getEvidenceMatrixReferences() != null
                        ? new ArrayList<>(metadata.getEvidenceMatrixReferences()) : new ArrayList<>())
                .relevanceJustifications(metadata.getRelevanceJustifications())
                .reviewedAt(metadata.getReviewedAt())
                .unlockedAt(LocalDateTime.now())
                .unlockedBy(adminId)
                .build();

        if (metadata.getPreviousReviews() == null) {
            metadata.setPreviousReviews(new ArrayList<>());
        }
        metadata.getPreviousReviews().add(historyRecord);

        metadata.setReviewDecision(null);
        metadata.setPrimaryReviewerId(null);
        metadata.setSecondaryReviewerId(null);
        metadata.setReviewedAt(null);
        metadata.setEvidenceMatrixReferences(new ArrayList<>());
        metadata.setRelevanceJustifications(null);

        profile.setProvenanceMetadata(metadata);
        profile.setStatus(CourseProfileStatus.DRAFT);

        return toAdminDTO(courseProfileRepository.save(profile));
    }

    @Transactional
    public CourseProfileAdminDTO activateProfile(Long id, String adminId) {
        CourseProfile profile = findProfileOrThrow(id);
        if (profile.getStatus() != CourseProfileStatus.REVIEW) {
            throw new IllegalStateException("Only REVIEW profiles can be activated.");
        }
        ProvenanceMetadata metadata = getOrInitMetadata(profile);
        if (metadata.getReviewDecision() != ReviewDecision.APPROVED) {
            throw new IllegalStateException("Profile must be APPROVED before activation.");
        }
        courseProfileValidator.validate(profile);

        Optional<CourseProfile> existingActive = courseProfileRepository.findByCourseIdAndStatus(
                profile.getCourse().getId(), CourseProfileStatus.ACTIVE);
        if (existingActive.isPresent() && !existingActive.get().getId().equals(profile.getId())) {
            throw new IllegalStateException("Another ACTIVE profile already exists for course: " + profile.getCourse().getId());
        }

        profile.setStatus(CourseProfileStatus.ACTIVE);
        return toAdminDTO(courseProfileRepository.save(profile));
    }

    @Transactional
    public CourseProfileAdminDTO archiveProfile(Long id, String adminId) {
        CourseProfile profile = findProfileOrThrow(id);
        if (profile.getStatus() != CourseProfileStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE profiles can be archived.");
        }
        ProvenanceMetadata metadata = getOrInitMetadata(profile);
        metadata.setArchivedBy(adminId);
        metadata.setArchivedAt(LocalDateTime.now());

        profile.setProvenanceMetadata(metadata);
        profile.setStatus(CourseProfileStatus.ARCHIVED);
        return toAdminDTO(courseProfileRepository.save(profile));
    }

    @Transactional
    public CourseProfileAdminDTO createNewVersion(Long id, String version, String adminId) {
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("New version must not be blank.");
        }
        CourseProfile sourceProfile = findProfileOrThrow(id);
        Long courseId = sourceProfile.getCourse().getId();
        if (courseProfileRepository.findByCourseIdAndVersion(courseId, version).isPresent()) {
            throw new IllegalStateException("Version already exists for course: " + version);
        }

        ProvenanceMetadata metadata = ProvenanceMetadata.builder()
                .primaryReviewerId(null)
                .secondaryReviewerId(null)
                .evidenceMatrixReferences(new ArrayList<>())
                .previousReviews(new ArrayList<>())
                .build();

        CourseProfile nextProfile = CourseProfile.builder()
                .course(sourceProfile.getCourse())
                .version(version)
                .status(CourseProfileStatus.DRAFT)
                .source(sourceProfile.getSource())
                .interestWeightsJson(sourceProfile.getInterestWeightsJson())
                .aptitudeWeightsJson(sourceProfile.getAptitudeWeightsJson())
                .riasecWeightsJson(sourceProfile.getRiasecWeightsJson())
                .studyWeightsJson(sourceProfile.getStudyWeightsJson())
                .situationalWeightsJson(sourceProfile.getSituationalWeightsJson())
                .build();
        nextProfile.setProvenanceMetadata(metadata);

        return toAdminDTO(courseProfileRepository.save(nextProfile));
    }

    private CourseProfile findProfileOrThrow(Long id) {
        return courseProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CourseProfile not found: " + id));
    }

    private ProvenanceMetadata getOrInitMetadata(CourseProfile profile) {
        ProvenanceMetadata metadata = profile.getProvenanceMetadata();
        return metadata != null ? metadata : new ProvenanceMetadata();
    }

    private CourseProfileAdminDTO toAdminDTO(CourseProfile profile) {
        return CourseProfileAdminDTO.builder()
                .id(profile.getId())
                .courseId(profile.getCourse().getId())
                .courseName(profile.getCourse().getName())
                .version(profile.getVersion())
                .source(profile.getSource())
                .status(profile.getStatus())
                .interestWeights(profile.getInterestWeights())
                .aptitudeWeights(profile.getAptitudeWeights())
                .riasecWeights(profile.getRiasecWeights())
                .studyWeights(profile.getStudyWeights())
                .situationalWeights(profile.getSituationalWeights())
                .provenanceMetadata(profile.getProvenanceMetadata())
                .build();
    }
}
