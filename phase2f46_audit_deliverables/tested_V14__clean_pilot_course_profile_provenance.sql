-- V14__clean_pilot_course_profile_provenance.sql
-- Normalize pilot CourseProfile provenance metadata to canonical schema fields.
-- Preserves all weights, versions, statuses, and baseline rationales.
-- Enforces all-or-nothing execution: exactly 5 pilot profiles must match expected unreviewed state.
-- Individual updates verify ROW_COUNT() = 1.
-- Aborts immediately via SIGNAL SQLSTATE '45000' if unexpected data, genuine reviews, or missing rows are encountered.

DROP PROCEDURE IF EXISTS clean_pilot_course_profile_provenance;

DELIMITER //

CREATE PROCEDURE clean_pilot_course_profile_provenance()
BEGIN
    DECLARE v_valid_count INT DEFAULT 0;
    DECLARE v_updated_count INT DEFAULT 0;

    -- Pre-validation: Verify each of the five intended pilot profiles exists,
    -- matches its expected natural key (course_id, version 1.0),
    -- has status 'REVIEW', source 'EXPERT_BASELINE',
    -- and contains the unreviewed synthetic seed markers.
    SELECT COUNT(*) INTO v_valid_count
    FROM course_profiles cp
    JOIN courses c ON cp.course_id = c.id
    WHERE (
        (c.id = 1 AND c.name = 'Computer Science' AND cp.course_id = 1 AND cp.version = '1.0' AND cp.status = 'REVIEW' AND cp.source = 'EXPERT_BASELINE' AND cp.provenance_metadata_json LIKE '%"author":"Pilot Data Migration"%' AND cp.provenance_metadata_json LIKE '%"reviewer":"Expert Baseline Setup"%')
        OR (c.id = 2 AND c.name = 'Nursing' AND cp.course_id = 2 AND cp.version = '1.0' AND cp.status = 'REVIEW' AND cp.source = 'EXPERT_BASELINE' AND cp.provenance_metadata_json LIKE '%"author":"Pilot Data Migration"%' AND cp.provenance_metadata_json LIKE '%"reviewer":"Expert Baseline Setup"%')
        OR (c.id = 3 AND c.name = 'Mechanical Engineering' AND cp.course_id = 3 AND cp.version = '1.0' AND cp.status = 'REVIEW' AND cp.source = 'EXPERT_BASELINE' AND cp.provenance_metadata_json LIKE '%"author":"Pilot Data Migration"%' AND cp.provenance_metadata_json LIKE '%"reviewer":"Expert Baseline Setup"%')
        OR (c.id = 4 AND c.name = 'Business Administration' AND cp.course_id = 4 AND cp.version = '1.0' AND cp.status = 'REVIEW' AND cp.source = 'EXPERT_BASELINE' AND cp.provenance_metadata_json LIKE '%"author":"Pilot Data Migration"%' AND cp.provenance_metadata_json LIKE '%"reviewer":"Expert Baseline Setup"%')
        OR (c.id = 5 AND c.name = 'Graphic Design' AND cp.course_id = 5 AND cp.version = '1.0' AND cp.status = 'REVIEW' AND cp.source = 'EXPERT_BASELINE' AND cp.provenance_metadata_json LIKE '%"author":"Pilot Data Migration"%' AND cp.provenance_metadata_json LIKE '%"reviewer":"Expert Baseline Setup"%')
    );

    IF v_valid_count <> 5 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V14 validation failed: Exactly 5 unreviewed pilot profiles must match expected state. Aborting.';
    END IF;

    -- Update Course 1: Computer Science
    UPDATE course_profiles 
    SET provenance_metadata_json = '{"primaryReviewerId":null,"secondaryReviewerId":null,"evidenceMatrixReferences":[],"relevanceJustifications":"Emphasizes logical and analytical problem-solving in computational contexts, while retaining moderate practical application relevance.","reviewedAt":null,"validatedAt":null,"reviewDecision":null,"archivedBy":null,"archivedAt":null,"previousReviews":[]}',
        updated_at = CURRENT_TIMESTAMP
    WHERE course_id = 1 
      AND version = '1.0'
      AND status = 'REVIEW'
      AND source = 'EXPERT_BASELINE'
      AND provenance_metadata_json LIKE '%"author":"Pilot Data Migration"%'
      AND provenance_metadata_json LIKE '%"reviewer":"Expert Baseline Setup"%';

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V14 failed: Course 1 update did not affect exactly 1 row. Aborting.';
    END IF;

    -- Update Course 2: Nursing
    UPDATE course_profiles 
    SET provenance_metadata_json = '{"primaryReviewerId":null,"secondaryReviewerId":null,"evidenceMatrixReferences":[],"relevanceJustifications":"Heavily emphasizes stakeholder awareness and practical action orientation required for active patient care scenarios.","reviewedAt":null,"validatedAt":null,"reviewDecision":null,"archivedBy":null,"archivedAt":null,"previousReviews":[]}',
        updated_at = CURRENT_TIMESTAMP
    WHERE course_id = 2 
      AND version = '1.0'
      AND status = 'REVIEW'
      AND source = 'EXPERT_BASELINE'
      AND provenance_metadata_json LIKE '%"author":"Pilot Data Migration"%'
      AND provenance_metadata_json LIKE '%"reviewer":"Expert Baseline Setup"%';

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V14 failed: Course 2 update did not affect exactly 1 row. Aborting.';
    END IF;

    -- Update Course 3: Mechanical Engineering
    UPDATE course_profiles 
    SET provenance_metadata_json = '{"primaryReviewerId":null,"secondaryReviewerId":null,"evidenceMatrixReferences":[],"relevanceJustifications":"Balances realistic physical application with investigative analytical methodologies in structural and system design.","reviewedAt":null,"validatedAt":null,"reviewDecision":null,"archivedBy":null,"archivedAt":null,"previousReviews":[]}',
        updated_at = CURRENT_TIMESTAMP
    WHERE course_id = 3 
      AND version = '1.0'
      AND status = 'REVIEW'
      AND source = 'EXPERT_BASELINE'
      AND provenance_metadata_json LIKE '%"author":"Pilot Data Migration"%'
      AND provenance_metadata_json LIKE '%"reviewer":"Expert Baseline Setup"%';

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V14 failed: Course 3 update did not affect exactly 1 row. Aborting.';
    END IF;

    -- Update Course 4: Business Administration
    UPDATE course_profiles 
    SET provenance_metadata_json = '{"primaryReviewerId":null,"secondaryReviewerId":null,"evidenceMatrixReferences":[],"relevanceJustifications":"Focuses strongly on enterprising initiative, stakeholder negotiation, and structural prioritization within organizational settings.","reviewedAt":null,"validatedAt":null,"reviewDecision":null,"archivedBy":null,"archivedAt":null,"previousReviews":[]}',
        updated_at = CURRENT_TIMESTAMP
    WHERE course_id = 4 
      AND version = '1.0'
      AND status = 'REVIEW'
      AND source = 'EXPERT_BASELINE'
      AND provenance_metadata_json LIKE '%"author":"Pilot Data Migration"%'
      AND provenance_metadata_json LIKE '%"reviewer":"Expert Baseline Setup"%';

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V14 failed: Course 4 update did not affect exactly 1 row. Aborting.';
    END IF;

    -- Update Course 5: Graphic Design
    UPDATE course_profiles 
    SET provenance_metadata_json = '{"primaryReviewerId":null,"secondaryReviewerId":null,"evidenceMatrixReferences":[],"relevanceJustifications":"Requires high artistic aptitude, spatial pattern recognition, and flexible adaptive response to design problems.","reviewedAt":null,"validatedAt":null,"reviewDecision":null,"archivedBy":null,"archivedAt":null,"previousReviews":[]}',
        updated_at = CURRENT_TIMESTAMP
    WHERE course_id = 5 
      AND version = '1.0'
      AND status = 'REVIEW'
      AND source = 'EXPERT_BASELINE'
      AND provenance_metadata_json LIKE '%"author":"Pilot Data Migration"%'
      AND provenance_metadata_json LIKE '%"reviewer":"Expert Baseline Setup"%';

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V14 failed: Course 5 update did not affect exactly 1 row. Aborting.';
    END IF;

    -- Post-validation: Verify that all 5 rows now have clean provenance and zero unnormalized rows remain
    SELECT COUNT(*) INTO v_updated_count
    FROM course_profiles
    WHERE course_id IN (1, 2, 3, 4, 5)
      AND version = '1.0'
      AND provenance_metadata_json LIKE '%"primaryReviewerId":null%'
      AND provenance_metadata_json NOT LIKE '%"author":"Pilot Data Migration"%'
      AND provenance_metadata_json NOT LIKE '%"reviewer":"Expert Baseline Setup"%';

    IF v_updated_count <> 5 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V14 post-check failed: Exactly 5 pilot profiles must have normalized provenance.';
    END IF;

END //

DELIMITER ;

CALL clean_pilot_course_profile_provenance();

DROP PROCEDURE IF EXISTS clean_pilot_course_profile_provenance;
