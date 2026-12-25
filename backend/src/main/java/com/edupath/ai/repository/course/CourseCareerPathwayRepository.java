package com.edupath.ai.repository.course;

import com.edupath.ai.entity.course.CourseCareerPathway;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseCareerPathwayRepository extends JpaRepository<CourseCareerPathway, Long> {
    List<CourseCareerPathway> findByCourseId(Long courseId);
}
