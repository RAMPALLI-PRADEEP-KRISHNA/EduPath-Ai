package com.edupath.ai.entity.course;

import com.edupath.ai.entity.BaseEntity;
import com.edupath.ai.util.ProfileJsonUtils;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "course_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseProfile extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "version", nullable = false, length = 50)
    private String version;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 50)
    private CourseProfileStatus status;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "source", nullable = false, length = 50)
    private CourseProfileSource source;

    @Column(name = "interest_weights_json", columnDefinition = "TEXT")
    private String interestWeightsJson;

    @Column(name = "aptitude_weights_json", columnDefinition = "TEXT")
    private String aptitudeWeightsJson;

    @Column(name = "riasec_weights_json", columnDefinition = "TEXT")
    private String riasecWeightsJson;

    @Column(name = "study_weights_json", columnDefinition = "TEXT")
    private String studyWeightsJson;

    @Column(name = "situational_weights_json", columnDefinition = "TEXT")
    private String situationalWeightsJson;

    @Column(name = "provenance_metadata_json", columnDefinition = "TEXT")
    private String provenanceMetadataJson;

    @Transient
    public Map<String, BigDecimal> getInterestWeights() {
        return ProfileJsonUtils.parseBigDecimalMap(this.interestWeightsJson);
    }

    public void setInterestWeights(Map<String, BigDecimal> weights) {
        this.interestWeightsJson = ProfileJsonUtils.toJson(weights != null ? new LinkedHashMap<>(weights) : null);
    }

    @Transient
    public Map<String, BigDecimal> getAptitudeWeights() {
        return ProfileJsonUtils.parseBigDecimalMap(this.aptitudeWeightsJson);
    }

    public void setAptitudeWeights(Map<String, BigDecimal> weights) {
        this.aptitudeWeightsJson = ProfileJsonUtils.toJson(weights != null ? new LinkedHashMap<>(weights) : null);
    }

    @Transient
    public Map<String, BigDecimal> getRiasecWeights() {
        return ProfileJsonUtils.parseBigDecimalMap(this.riasecWeightsJson);
    }

    public void setRiasecWeights(Map<String, BigDecimal> weights) {
        this.riasecWeightsJson = ProfileJsonUtils.toJson(weights != null ? new LinkedHashMap<>(weights) : null);
    }

    @Transient
    public Map<String, StudyPairWeight> getStudyWeights() {
        return ProfileJsonUtils.parseStudyPairMap(this.studyWeightsJson);
    }

    public void setStudyWeights(Map<String, StudyPairWeight> weights) {
        this.studyWeightsJson = ProfileJsonUtils.toJson(weights != null ? new LinkedHashMap<>(weights) : null);
    }

    @Transient
    public Map<String, BigDecimal> getSituationalWeights() {
        return ProfileJsonUtils.parseBigDecimalMap(this.situationalWeightsJson);
    }

    public void setSituationalWeights(Map<String, BigDecimal> weights) {
        this.situationalWeightsJson = ProfileJsonUtils.toJson(weights != null ? new LinkedHashMap<>(weights) : null);
    }

    @Transient
    public ProvenanceMetadata getProvenanceMetadata() {
        ProvenanceMetadata md = ProfileJsonUtils.fromJson(this.provenanceMetadataJson, ProvenanceMetadata.class);
        return md != null ? md : new ProvenanceMetadata();
    }

    public void setProvenanceMetadata(ProvenanceMetadata metadata) {
        this.provenanceMetadataJson = ProfileJsonUtils.toJson(metadata);
    }
}
