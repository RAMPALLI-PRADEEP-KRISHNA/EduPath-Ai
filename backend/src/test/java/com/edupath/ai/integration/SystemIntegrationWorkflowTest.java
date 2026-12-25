package com.edupath.ai.integration;

import com.edupath.ai.entity.*;
import com.edupath.ai.entity.course.*;
import com.edupath.ai.repository.FeatureSnapshotRepository;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.repository.StudentRepository;
import com.edupath.ai.repository.course.CourseRepository;
import com.edupath.ai.security.JwtService;
import com.edupath.ai.service.recommendation.v2.V2RecommendationOrchestrator;
import com.edupath.ai.service.recommendation.v2.V2RecommendationPersistenceService;
import com.edupath.ai.service.recommendation.v2.model.CourseRecommendationExplanation;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SystemIntegrationWorkflowTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private QuizSessionRepository quizSessionRepository;
    @Autowired
    private FeatureSnapshotRepository featureSnapshotRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private V2RecommendationOrchestrator v2RecommendationOrchestrator;
    @Autowired
    private V2RecommendationPersistenceService v2RecommendationPersistenceService;

    private String adminToken;
    private String studentToken;
    private Student student;
    private Course testCourse;

    @BeforeEach
    void setUp() {
        Student admin = studentRepository.save(Student.builder()
                .fullName("Admin User")
                .email("admin_" + System.nanoTime() + "@test.com")
                .passwordHash(passwordEncoder.encode("AdminPass123!"))
                .currentClass(12)
                .board("CBSE")
                .state("Delhi")
                .role(Role.ADMIN)
                .build());
        student = studentRepository.save(Student.builder()
                .fullName("Student User")
                .email("student_" + System.nanoTime() + "@test.com")
                .passwordHash(passwordEncoder.encode("StudentPass123!"))
                .currentClass(12)
                .board("CBSE")
                .state("Delhi")
                .role(Role.STUDENT)
                .build());

        adminToken = jwtService.generateAccessToken(admin.getEmail(), "ADMIN");
        studentToken = jwtService.generateAccessToken(student.getEmail(), "STUDENT");

        testCourse = courseRepository.save(Course.builder()
                .name("Integration Test Course " + System.nanoTime())
                .category(CourseCategory.Technology)
                .description("Test course for lifecycle verification")
                .build());
    }

    private Map<String, Object> buildValidWeightsPayload() {
        Map<String, BigDecimal> interest = new LinkedHashMap<>();
        interest.put("Technology & Computing", new BigDecimal("0.4000"));
        interest.put("Engineering & Applied Technology", new BigDecimal("0.2000"));
        interest.put("Science & Research", new BigDecimal("0.1000"));
        interest.put("Health & Life Sciences", new BigDecimal("0.0000"));
        interest.put("Business & Entrepreneurship", new BigDecimal("0.0500"));
        interest.put("Finance & Economics", new BigDecimal("0.0000"));
        interest.put("Creative & Design", new BigDecimal("0.0500"));
        interest.put("Communication & Media", new BigDecimal("0.0000"));
        interest.put("Social & Human Services", new BigDecimal("0.0000"));
        interest.put("Law, Public Policy & Society", new BigDecimal("0.0000"));
        interest.put("Data & Analytics", new BigDecimal("0.1500"));
        interest.put("Practical, Skilled & Applied Work", new BigDecimal("0.0500"));

        Map<String, BigDecimal> aptitude = new LinkedHashMap<>();
        aptitude.put("Numerical", new BigDecimal("0.3000"));
        aptitude.put("Logical", new BigDecimal("0.3000"));
        aptitude.put("Pattern", new BigDecimal("0.2000"));
        aptitude.put("Analytical", new BigDecimal("0.1500"));
        aptitude.put("Verbal", new BigDecimal("0.0500"));

        Map<String, BigDecimal> riasec = new LinkedHashMap<>();
        riasec.put("R", new BigDecimal("0.2500"));
        riasec.put("I", new BigDecimal("0.4500"));
        riasec.put("A", new BigDecimal("0.1000"));
        riasec.put("S", new BigDecimal("0.0500"));
        riasec.put("E", new BigDecimal("0.0500"));
        riasec.put("C", new BigDecimal("0.1000"));

        Map<String, StudyPairWeight> study = new LinkedHashMap<>();
        study.put("Structured", new StudyPairWeight("Structured", "Flexible", new BigDecimal("0.7000"), new BigDecimal("0.3000")));
        study.put("Theory", new StudyPairWeight("Theory", "Application", new BigDecimal("0.4000"), new BigDecimal("0.6000")));
        study.put("Independent", new StudyPairWeight("Independent", "Collaborative", new BigDecimal("0.5000"), new BigDecimal("0.5000")));
        study.put("Deep Exploration", new StudyPairWeight("Deep Exploration", "Efficient Completion", new BigDecimal("0.6000"), new BigDecimal("0.4000")));
        study.put("Planned", new StudyPairWeight("Planned", "Adaptive Response", new BigDecimal("0.6500"), new BigDecimal("0.3500")));

        Map<String, BigDecimal> situational = new LinkedHashMap<>();
        situational.put("Analytical Decision-Making", new BigDecimal("0.4000"));
        situational.put("Practical Action Orientation", new BigDecimal("0.3000"));
        situational.put("Stakeholder Awareness", new BigDecimal("0.1500"));
        situational.put("Trade-off & Prioritization", new BigDecimal("0.1500"));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("interestWeights", interest);
        payload.put("aptitudeWeights", aptitude);
        payload.put("riasecWeights", riasec);
        payload.put("studyWeights", study);
        payload.put("situationalWeights", situational);
        return payload;
    }

    @Test
    void fullAdminLifecycle_andNegativeWorkflows() throws Exception {
        // 1. Create DRAFT
        String createBody = objectMapper.writeValueAsString(Map.of(
                "courseId", testCourse.getId(),
                "version", "v99.0",
                "source", "EXPERT_BASELINE"
        ));
        MvcResult createRes = mockMvc.perform(post("/api/admin/course-profiles")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode created = objectMapper.readTree(createRes.getResponse().getContentAsString());
        long profileId = created.get("id").asLong();
        assertEquals("DRAFT", created.get("status").asText());

        // Negative: activating DRAFT directly -> 409
        mockMvc.perform(post("/api/admin/course-profiles/" + profileId + "/activate")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());

        // 2. Edit DRAFT weights
        mockMvc.perform(put("/api/admin/course-profiles/" + profileId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildValidWeightsPayload())))
                .andExpect(status().isOk());

        // 3. Submit for REVIEW
        MvcResult submitRes = mockMvc.perform(post("/api/admin/course-profiles/" + profileId + "/submit")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals("REVIEW", objectMapper.readTree(submitRes.getResponse().getContentAsString()).get("status").asText());

        // 4. Review APPROVED
        String reviewBody = objectMapper.writeValueAsString(Map.of(
                "evidenceMatrixReferences", List.of("SME-INT-01"),
                "relevanceJustifications", "Validated in integration test",
                "decision", "APPROVED"
        ));
        mockMvc.perform(post("/api/admin/course-profiles/" + profileId + "/review")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewBody))
                .andExpect(status().isOk());

        // 5. Activate ACTIVE
        MvcResult activateRes = mockMvc.perform(post("/api/admin/course-profiles/" + profileId + "/activate")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals("ACTIVE", objectMapper.readTree(activateRes.getResponse().getContentAsString()).get("status").asText());

        // Negative: editing ACTIVE profile -> 409
        mockMvc.perform(put("/api/admin/course-profiles/" + profileId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildValidWeightsPayload())))
                .andExpect(status().isConflict());

        // 6. V2 Recommendations on a submitted session with FeatureSnapshot
        QuizSession session = quizSessionRepository.save(QuizSession.builder()
                .student(student)
                .status(QuizSessionStatus.SUBMITTED)
                .startedAt(LocalDateTime.now().minusMinutes(5))
                .submittedAt(LocalDateTime.now())
                .build());
        featureSnapshotRepository.save(FeatureSnapshot.builder()
                .quizSession(session)
                .aptitudeScore(new BigDecimal("85.00"))
                .interestProfileJson("{\"Technology & Computing\":90.0,\"Engineering & Applied Technology\":80.0,\"Science & Research\":70.0,\"Health & Life Sciences\":20.0,\"Business & Entrepreneurship\":40.0,\"Finance & Economics\":30.0,\"Creative & Design\":50.0,\"Communication & Media\":40.0,\"Social & Human Services\":20.0,\"Law, Public Policy & Society\":20.0,\"Data & Analytics\":80.0,\"Practical, Skilled & Applied Work\":60.0}")
                .aptitudeDomainsJson("{\"Numerical\":85.0,\"Logical\":85.0,\"Pattern\":80.0,\"Analytical\":80.0,\"Verbal\":70.0}")
                .riasecProfileJson("{\"R\":75.0,\"I\":90.0,\"A\":40.0,\"S\":30.0,\"E\":40.0,\"C\":50.0}")
                .studyProfileJson("{\"Structured\":70.0,\"Flexible\":30.0,\"Theory\":40.0,\"Application\":60.0,\"Independent\":50.0,\"Collaborative\":50.0,\"Deep Exploration\":60.0,\"Efficient Completion\":40.0,\"Planned\":65.0,\"Adaptive Response\":35.0}")
                .situationalProfileJson("{\"Analytical Decision-Making\":85.0,\"Practical Action Orientation\":80.0,\"Stakeholder Awareness\":60.0,\"Trade-off & Prioritization\":70.0}")
                .diagnosticMetricsJson("{\"riasecMeasurementStatus\":{\"I\":\"SUFFICIENT_EVIDENCE\"}}")
                .build());

        List<CourseRecommendationExplanation> explanations = v2RecommendationOrchestrator.generateRecommendations(session);
        v2RecommendationPersistenceService.persistRecommendations(session, "2.0", "2.0", explanations);

        MvcResult recRes = mockMvc.perform(get("/api/v2/recommendations/" + session.getId())
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode recJson = objectMapper.readTree(recRes.getResponse().getContentAsString());
        assertTrue(recJson.get("recommendations").size() >= 1);

        // Negative: duplicate quiz submission -> 409
        mockMvc.perform(post("/api/v1/quiz-sessions/" + session.getId() + "/submit")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isConflict());

        // 7. Create new version from ACTIVE profile
        MvcResult newVerRes = mockMvc.perform(post("/api/admin/course-profiles/" + profileId + "/new-version")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\":\"v99.1\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        assertEquals("DRAFT", objectMapper.readTree(newVerRes.getResponse().getContentAsString()).get("status").asText());

        // 8. Archive ACTIVE profile
        MvcResult archiveRes = mockMvc.perform(post("/api/admin/course-profiles/" + profileId + "/archive")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals("ARCHIVED", objectMapper.readTree(archiveRes.getResponse().getContentAsString()).get("status").asText());

        // 9. Verify course history contains both versions
        MvcResult histRes = mockMvc.perform(get("/api/admin/course-profiles/course/" + testCourse.getId() + "/history")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals(2, objectMapper.readTree(histRes.getResponse().getContentAsString()).size());
    }
}
