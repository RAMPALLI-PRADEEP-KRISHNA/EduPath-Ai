package com.edupath.ai.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "recommendation_rules")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", nullable = false)
    private RuleVersion version;

    @Column(name = "rule_type", nullable = false)
    private String ruleType;

    @Column(name = "condition_payload", columnDefinition = "TEXT")
    private String conditionPayload;

    @Column(name = "adjustment_weight", precision = 5, scale = 2)
    private BigDecimal adjustmentWeight;

    @Column(name = "explanation_template", columnDefinition = "TEXT")
    private String explanationTemplate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
