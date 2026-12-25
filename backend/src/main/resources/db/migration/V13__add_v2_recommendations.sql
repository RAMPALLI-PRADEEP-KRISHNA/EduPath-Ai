-- V13: Add V2 persisted recommendations table
CREATE TABLE v2_recommendations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    quiz_session_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    course_profile_id BIGINT NOT NULL,
    assessment_version VARCHAR(50) NOT NULL,
    scoring_version VARCHAR(50) NOT NULL,
    rank_order INT NOT NULL,
    course_fit DECIMAL(5,4) NOT NULL,
    interest_compatibility DECIMAL(5,4) DEFAULT NULL,
    aptitude_compatibility DECIMAL(5,4) DEFAULT NULL,
    riasec_compatibility DECIMAL(5,4) DEFAULT NULL,
    study_compatibility DECIMAL(5,4) DEFAULT NULL,
    situational_compatibility DECIMAL(5,4) DEFAULT NULL,
    strengths_json TEXT,
    areas_to_explore_json TEXT,
    context_json TEXT,
    career_pathways_json TEXT,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_v2_rec_session_course (quiz_session_id, course_id),
    UNIQUE KEY uq_v2_rec_session_rank (quiz_session_id, rank_order),
    KEY fk_v2_rec_course (course_id),
    KEY fk_v2_rec_course_profile (course_profile_id),
    CONSTRAINT fk_v2_rec_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT fk_v2_rec_course_profile FOREIGN KEY (course_profile_id) REFERENCES course_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_v2_rec_session FOREIGN KEY (quiz_session_id) REFERENCES quiz_sessions (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_v2_recs_session_id ON v2_recommendations (quiz_session_id);
