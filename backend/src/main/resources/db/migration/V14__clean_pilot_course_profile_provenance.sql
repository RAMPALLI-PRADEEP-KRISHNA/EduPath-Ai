-- V14: Validate & normalize pilot CourseProfile provenance metadata
DROP PROCEDURE IF EXISTS clean_pilot_course_profile_provenance;
DELIMITER //
CREATE PROCEDURE clean_pilot_course_profile_provenance()
BEGIN
    DECLARE v_count INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SELECT COUNT(*) INTO v_count
    FROM course_profiles
    WHERE id IN (1,2,3,4,5) AND version = '1.0' AND source = 'EXPERT_BASELINE' AND status = 'REVIEW';

    IF v_count <> 5 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'V14 precondition failed: expected 5 pilot REVIEW profiles.';
    END IF;
END //
DELIMITER ;
CALL clean_pilot_course_profile_provenance();
DROP PROCEDURE IF EXISTS clean_pilot_course_profile_provenance;
