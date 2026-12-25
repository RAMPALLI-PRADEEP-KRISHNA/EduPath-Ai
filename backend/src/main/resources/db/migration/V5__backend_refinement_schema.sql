-- ─────────────────────────────────────────────────────────────
-- V5: Backend Refinement & Stabilization Schema Update
-- ─────────────────────────────────────────────────────────────

-- 1. Add supporting_factors to recommendations for deep explainability
ALTER TABLE recommendations
ADD COLUMN supporting_factors TEXT;

-- 2. Expand student_feedbacks for complete ML/Optimizer data capture
ALTER TABLE student_feedbacks
ADD COLUMN top_recommendations TEXT, -- Stores JSON payload of what was shown
ADD COLUMN actual_selected_course VARCHAR(255), -- What the student eventually studied/did
ADD COLUMN recommendation_helpfulness INT CHECK (recommendation_helpfulness BETWEEN 1 AND 5); -- Distinct from satisfaction rating

-- 3. Create Recommendation Audit Logs (Immutable Traceability)
CREATE TABLE recommendation_audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    snapshot_id BIGINT NOT NULL,
    rule_version_id BIGINT,
    generated_recommendations_json TEXT NOT NULL, -- The final output frozen in time
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_session FOREIGN KEY (session_id) REFERENCES quiz_sessions(id) ON DELETE CASCADE,
    CONSTRAINT fk_audit_snapshot FOREIGN KEY (snapshot_id) REFERENCES feature_snapshots(id) ON DELETE CASCADE,
    CONSTRAINT fk_audit_rule_version FOREIGN KEY (rule_version_id) REFERENCES rule_versions(id) ON DELETE SET NULL
);
