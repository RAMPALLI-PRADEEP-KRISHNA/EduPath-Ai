package com.edupath.ai.entity;

import com.edupath.ai.entity.course.Course;
import com.edupath.ai.entity.course.CourseProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "v2_recommendations",
        indexes = {
                @Index(name = "idx_v2_recs_session_id", columnList = "quiz_session_id"),
                @Index(name = "idx_v2_recs_session_rank", columnList = "quiz_session_id, rank_order")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class V2Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_session_id", nullable = false)
    private QuizSession quizSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_profile_id", nullable = false)
    private CourseProfile courseProfile;

    @Column(name = "assessment_version", nullable = false, length = 50)
    private String assessmentVersion;

    @Column(name = "scoring_version", nullable = false, length = 50)
    private String scoringVersion;

    @Column(name = "rank_order", nullable = false)
    private Integer rankOrder;

    @Column(name = "course_fit", nullable = false, precision = 5, scale = 4)
    private BigDecimal courseFit;

    @Column(name = "interest_compatibility", precision = 5, scale = 4)
    private BigDecimal interestCompatibility;

    @Column(name = "aptitude_compatibility", precision = 5, scale = 4)
    private BigDecimal aptitudeCompatibility;

    @Column(name = "riasec_compatibility", precision = 5, scale = 4)
    private BigDecimal riasecCompatibility;

    @Column(name = "study_compatibility", precision = 5, scale = 4)
    private BigDecimal studyCompatibility;

    @Column(name = "situational_compatibility", precision = 5, scale = 4)
    private BigDecimal situationalCompatibility;

    @Column(name = "strengths_json", columnDefinition = "TEXT")
    private String strengthsJson;

    @Column(name = "areas_to_explore_json", columnDefinition = "TEXT")
    private String areasToExploreJson;

    @Column(name = "context_json", columnDefinition = "TEXT")
    private String contextJson;

    @Column(name = "career_pathways_json", columnDefinition = "TEXT")
    private String careerPathwaysJson;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
