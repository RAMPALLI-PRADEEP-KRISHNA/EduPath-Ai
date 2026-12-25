-- V8: University V2 schema update
ALTER TABLE questions
    MODIFY COLUMN category
        ENUM(
            'APTITUDE',
            'INTEREST',
            'PERSONALITY_RIASEC',
            'COMFORT_VS_PERFORMANCE',
            'SITUATIONAL',
            'PARENT_PRESSURE',
            'PERSONALITY',
            'STUDY_PERFORMANCE',
            'MENTAL_READINESS',
            'EXTERNAL_INFLUENCE'
        ) NOT NULL,
    ADD COLUMN metadata_json TEXT AFTER options_json;

ALTER TABLE feature_snapshots
    ADD COLUMN assessment_version VARCHAR(50) DEFAULT NULL,
    ADD COLUMN scoring_version VARCHAR(50) DEFAULT NULL,
    ADD COLUMN aptitude_domains_json TEXT,
    ADD COLUMN interest_profile_json TEXT,
    ADD COLUMN riasec_profile_json TEXT,
    ADD COLUMN study_profile_json TEXT,
    ADD COLUMN situational_profile_json TEXT,
    ADD COLUMN mental_readiness_json TEXT,
    ADD COLUMN external_influence_json TEXT,
    ADD COLUMN diagnostic_metrics_json TEXT;
