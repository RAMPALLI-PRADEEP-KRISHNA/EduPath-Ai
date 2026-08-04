package com.edupath.ai.dto.student;

import com.edupath.ai.entity.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {

    private Long id;
    private String email;
    private String fullName;
    private LocalDate dateOfBirth;
    private Gender gender;
    private Integer currentClass;
    private String board;
    private String state;
    private String city;
    private String schoolName;
    private String interests;
    private Integer mathMarks;
    private Integer scienceMarks;
    private Integer englishMarks;
    private com.edupath.ai.entity.LanguagePreference preferredLanguage;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
