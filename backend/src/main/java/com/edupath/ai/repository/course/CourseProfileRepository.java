package com.edupath.ai.repository.course;

import com.edupath.ai.entity.course.CourseProfile;
import com.edupath.ai.entity.course.CourseProfileStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseProfileRepository extends JpaRepository<CourseProfile, Long> {
    Optional<CourseProfile> findByCourseIdAndStatus(Long courseId, CourseProfileStatus status);
    List<CourseProfile> findByCourseId(Long courseId);
    Optional<CourseProfile> findByCourseIdAndVersion(Long courseId, String version);
    List<CourseProfile> findByStatus(CourseProfileStatus status);
}
