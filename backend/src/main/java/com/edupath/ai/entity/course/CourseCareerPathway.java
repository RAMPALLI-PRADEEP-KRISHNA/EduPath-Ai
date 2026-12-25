package com.edupath.ai.entity.course;

import com.edupath.ai.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "course_career_pathways")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseCareerPathway extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "pathway_identifier", nullable = false, length = 100)
    private String pathwayIdentifier;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
}
