package com.edupath.ai.dto.admin;

import com.edupath.ai.entity.course.CourseProfileSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseProfileCreateRequest {
    @NotNull(message = "Course ID is required.")
    private Long courseId;

    @NotBlank(message = "Version is required.")
    private String version;

    @NotNull(message = "Source is required.")
    private CourseProfileSource source;
}
