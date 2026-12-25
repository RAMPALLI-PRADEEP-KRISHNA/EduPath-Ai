package com.edupath.ai.security;

import com.edupath.ai.config.JwtProperties;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.QuizSessionStatus;
import com.edupath.ai.entity.Role;
import com.edupath.ai.entity.Student;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.repository.StudentRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityAuditRegressionTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private QuizSessionRepository quizSessionRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private JwtProperties jwtProperties;

    private Student studentA;
    private Student studentB;
    private QuizSession sessionA;
    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setUp() {
        studentA = studentRepository.save(Student.builder()
                .fullName("Student A")
                .email("sec_a_" + System.nanoTime() + "@test.com")
                .passwordHash(passwordEncoder.encode("Password123!"))
                .currentClass(12)
                .board("CBSE")
                .state("Maharashtra")
                .role(Role.STUDENT)
                .build());
        studentB = studentRepository.save(Student.builder()
                .fullName("Student B")
                .email("sec_b_" + System.nanoTime() + "@test.com")
                .passwordHash(passwordEncoder.encode("Password123!"))
                .currentClass(12)
                .board("CBSE")
                .state("Karnataka")
                .role(Role.STUDENT)
                .build());

        sessionA = quizSessionRepository.save(QuizSession.builder()
                .student(studentA)
                .status(QuizSessionStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .build());

        tokenA = jwtService.generateAccessToken(studentA.getEmail(), "STUDENT");
        tokenB = jwtService.generateAccessToken(studentB.getEmail(), "STUDENT");
    }

    @Test
    void publicActuatorHealth_returns200() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticatedRequests_return401() throws Exception {
        mockMvc.perform(get("/api/v1/quiz-sessions"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/course-profiles"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/admin/course-profiles/1/activate"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredAndTamperedJwt_return401() throws Exception {
        String expiredToken = Jwts.builder()
                .subject(studentA.getEmail())
                .claim("role", "STUDENT")
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8)))
                .compact();

        mockMvc.perform(get("/api/v1/quiz-sessions")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());

        String tamperedToken = tokenA.substring(0, tokenA.length() - 4) + "XXXX";
        mockMvc.perform(get("/api/v1/quiz-sessions")
                        .header("Authorization", "Bearer " + tamperedToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void crossStudentSessionAccess_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/quiz-sessions/" + sessionA.getId())
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/quiz-sessions/" + sessionA.getId() + "/answers")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v2/recommendations/" + sessionA.getId())
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

    @Test
    void studentAccessToAdminEndpoints_returns403() throws Exception {
        mockMvc.perform(get("/api/admin/course-profiles")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/course-profiles/1/activate")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden());
    }
}
