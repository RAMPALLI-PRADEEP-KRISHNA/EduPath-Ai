package com.edupath.ai.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "rule_versions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_name", nullable = false)
    private String versionName;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "activated_at")
    private LocalDateTime activatedAt;

    @Column(name = "approved_by")
    private String approvedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
