package com.edupath.ai.dto.student;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 150, message = "Full name must not exceed 150 characters")
    private String fullName;

    private LocalDate dateOfBirth;

    @Size(max = 20, message = "Gender must not exceed 20 characters")
    private String gender;

    @NotNull(message = "Current class is required")
    @Min(value = 8, message = "Current class must be between 8 and 12")
    @Max(value = 12, message = "Current class must be between 8 and 12")
    private Integer currentClass;

    @NotBlank(message = "Board is required")
    @Size(max = 50, message = "Board must not exceed 50 characters")
    private String board;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Size(max = 200, message = "School name must not exceed 200 characters")
    private String schoolName;

    @Size(max = 1000, message = "Interests must not exceed 1000 characters")
    private String interests;
}
