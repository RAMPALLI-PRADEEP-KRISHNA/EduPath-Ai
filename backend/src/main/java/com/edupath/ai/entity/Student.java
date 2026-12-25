package com.edupath.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "students",
        indexes = {
                @Index(name = "idx_students_email", columnList = "email"),
                @Index(name = "idx_students_state", columnList = "state"),
                @Index(name = "idx_students_enabled", columnList = "enabled")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = {"passwordHash", "quizSessions", "recommendations"})
public class Student extends BaseEntity {

    @NotBlank
    @Email
    @Size(max = 255)
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @NotBlank
    @Size(max = 255)
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @NotBlank
    @Size(max = 150)
    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Gender gender;

    @NotNull
    @Column(name = "current_class", nullable = false)
    private Integer currentClass;

    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String board;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String state;

    @Size(max = 100)
    @Column(length = 100)
    private String city;

    @Size(max = 200)
    @Column(name = "school_name", length = 200)
    private String schoolName;

    @Size(max = 1000)
    @Column(columnDefinition = "TEXT")
    private String interests;

    @Column(name = "math_marks")
    private Integer mathMarks;

    @Column(name = "science_marks")
    private Integer scienceMarks;

    @Column(name = "english_marks")
    private Integer englishMarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_language", length = 20)
    private LanguagePreference preferredLanguage;

    @NotNull
    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Role role = Role.STUDENT;

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    @Builder.Default
    private List<QuizSession> quizSessions = new ArrayList<>();

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Recommendation> recommendations = new ArrayList<>();
}
