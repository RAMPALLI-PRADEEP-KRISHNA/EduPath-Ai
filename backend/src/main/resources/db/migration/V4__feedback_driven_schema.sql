-- ─────────────────────────────────────────────────────────────
-- V4: Feedback-Driven Self-Learning Architecture Schema
-- ─────────────────────────────────────────────────────────────

-- 1. Feature Snapshots (Immutable inputs for rules & analysis)
CREATE TABLE feature_snapshots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    interest_score DECIMAL(5,2),
    aptitude_score DECIMAL(5,2),
    personality_score DECIMAL(5,2),
    academic_score DECIMAL(5,2),
    primary_riasec VARCHAR(1),
    secondary_riasec VARCHAR(1),
    parent_pressure_flag BOOLEAN DEFAULT FALSE,
    rote_learner_flag BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fs_session FOREIGN KEY (session_id) REFERENCES quiz_sessions(id) ON DELETE CASCADE
);

-- 2. Rule Versions (Tracks which ruleset is active)
CREATE TABLE rule_versions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version_name VARCHAR(50) NOT NULL,
    is_active BOOLEAN DEFAULT FALSE,
    activated_at TIMESTAMP NULL,
    approved_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Recommendation Rules (Human-readable rules)
CREATE TABLE recommendation_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version_id BIGINT NOT NULL,
    rule_type VARCHAR(50) NOT NULL, -- e.g., 'FILTER', 'BOOST', 'PENALTY'
    condition_payload TEXT, -- JSON logic e.g. {"flag": "rote_learner", "target": "THEORETICAL"}
    adjustment_weight DECIMAL(5,2),
    explanation_template TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rr_version FOREIGN KEY (version_id) REFERENCES rule_versions(id) ON DELETE CASCADE
);

-- 4. Alter Recommendations (To store confidence & explainability)
ALTER TABLE recommendations
ADD COLUMN confidence_score DECIMAL(5,2),
ADD COLUMN rule_version_id BIGINT,
ADD COLUMN explanation TEXT,
ADD CONSTRAINT fk_rec_rule_version FOREIGN KEY (rule_version_id) REFERENCES rule_versions(id) ON DELETE SET NULL;

-- 5. Student Feedbacks (The learning target)
CREATE TABLE student_feedbacks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    session_id BIGINT NOT NULL,
    snapshot_id BIGINT NOT NULL,
    rule_version_id BIGINT,
    chosen_course VARCHAR(255),
    satisfaction_rating INT CHECK (satisfaction_rating BETWEEN 1 AND 5),
    feedback_text TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sf_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_sf_session FOREIGN KEY (session_id) REFERENCES quiz_sessions(id) ON DELETE CASCADE,
    CONSTRAINT fk_sf_snapshot FOREIGN KEY (snapshot_id) REFERENCES feature_snapshots(id),
    CONSTRAINT fk_sf_rule_version FOREIGN KEY (rule_version_id) REFERENCES rule_versions(id)
);

-- 6. Feedback Analysis (Output of the Optimizer)
CREATE TABLE feedback_analysis (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_id BIGINT NOT NULL,
    success_rate DECIMAL(5,2),
    suggested_action VARCHAR(50), -- e.g., 'INCREASE_WEIGHT', 'DISABLE'
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fa_rule FOREIGN KEY (rule_id) REFERENCES recommendation_rules(id) ON DELETE CASCADE
);

-- Insert the default V1 ruleset
INSERT INTO rule_versions (version_name, is_active, activated_at, approved_by) 
VALUES ('V1_HEURISTIC_BASE', TRUE, CURRENT_TIMESTAMP, 'SYSTEM_INIT');

-- Insert a sample rule (Rote Learner Penalty on Theoretical careers)
INSERT INTO recommendation_rules (version_id, rule_type, condition_payload, adjustment_weight, explanation_template)
VALUES (
    1, 
    'PENALTY', 
    '{"flag": "rote_learner_flag", "operator": "==", "value": true}', 
    -20.00, 
    'Rank reduced because your profile suggests a rote-learning pattern, making highly theoretical tracks less optimal.'
);
