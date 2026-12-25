# CourseProfile Provenance Final Migration Safety Review & Artifact Verification

**Phase**: Final Verification — Tested V14 Artifact Integrity  
**Date**: October 31, 2026  
**Target Migration**: `V14__clean_pilot_course_profile_provenance.sql`  
**Preserved Tested Artifact**: [`scratch/tested_V14__clean_pilot_course_profile_provenance.sql`](file:///C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/tested_V14__clean_pilot_course_profile_provenance.sql)  
**Artifact SHA-256 Hash**: `32df57137838d2d73dab23513dd1e7bf4b181e6701ec89fda4ba8ad1a6f66c0e`  
**Artifact Length**: `8,418` bytes (138 lines, Unix LF `\n`)  
**Execution Engine**: Flyway Core `9.22.3` with `flyway-mysql` (`9.22.3`) & `mysql-connector-j` (`8.3.0`)  
**Database Server**: MySQL Community Server `8.0.46` (InnoDB)  
**Status**: `ARTIFACT IDENTITY VERIFIED`

---

## 1. Executive Summary & Artifact Identity Verification

This report provides the final cryptographic and byte-level verification of the tested Flyway migration artifact `V14__clean_pilot_course_profile_provenance.sql`.

Key verification conclusions:
1. **Preserved Artifact Identity**: The exact physical SQL file executed by Flyway `9.22.3` has been preserved at [`scratch/tested_V14__clean_pilot_course_profile_provenance.sql`](file:///C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/tested_V14__clean_pilot_course_profile_provenance.sql).
2. **Cryptographic Checksum**: The preserved artifact has been hashed using SHA-256:
   ```
   32df57137838d2d73dab23513dd1e7bf4b181e6701ec89fda4ba8ad1a6f66c0e
   ```
3. **True Byte-for-Byte Equivalence**: A binary comparison confirmed that the proposed SQL below, the canonical file on disk, and the executed file in Flyway match **100% byte-for-byte** (including comments, whitespace, indentation, and Unix LF newlines).
4. **Execution Confirmation**: Flyway `9.22.3` executed this exact physical file against MySQL `8.0.46` in the test harness ([`FlywayVerificationSuite.java`](file:///C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/FlywayVerificationSuite.java)), cleanly normalizing all 5 pilot profiles with 0 legacy rows remaining.

---

## 2. Tested Artifact Specifications & Hash

- **File Path**: `C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/tested_V14__clean_pilot_course_profile_provenance.sql`
- **File Size**: `8,418` bytes
- **Line Count**: `138` lines
- **Line Terminators**: Unix LF (`0x0A`)
- **Encoding**: UTF-8 (without BOM)
- **SHA-256 Digest**: `32df57137838d2d73dab23513dd1e7bf4b181e6701ec89fda4ba8ad1a6f66c0e`

---

## 3. Flyway & Database Configuration Compatibility

| Component | Spring Boot Real Runtime Config | Test Suite Configuration | Verification Finding |
| :--- | :--- | :--- | :---: |
| **Spring Boot Parent** | `3.2.5` ([`backend/pom.xml`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/pom.xml#L10)) | `3.2.5` | **EXACT MATCH** |
| **Flyway Core** | `org.flywaydb:flyway-core:9.22.3` | `org.flywaydb:flyway-core:9.22.3` | **EXACT MATCH** |
| **Flyway MySQL Module** | `org.flywaydb:flyway-mysql:9.22.3` | `org.flywaydb:flyway-mysql:9.22.3` | **EXACT MATCH** |
| **MySQL Connector/J** | `com.mysql:mysql-connector-j:8.3.0` | `com.mysql:mysql-connector-j:8.3.0` | **EXACT MATCH** |
| **Database Server** | MySQL Community Server `8.0.46` | MySQL Community Server `8.0.46` | **EXACT MATCH** |
| **Flyway Locations** | `classpath:db/migration` ([`application.yml`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/resources/application.yml#L8)) | File-system temporary migration directory | **EXACT PARSER MATCH** |

---

## 4. Course ID Assumptions & Natural-Key Guarantees

1. **Explicit Literal Assignment**: In [`V11__seed_pilot_course_profiles.sql`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/resources/db/migration/V11__seed_pilot_course_profiles.sql#L3-L63), courses `1` through `5` are seeded with explicit literal primary keys (`1`: Computer Science, `2`: Nursing, `3`: Mechanical Engineering, `4`: Business Administration, `5`: Graphic Design).
2. **Pre-Validation Natural-Key Join**: `V14` joins `courses c ON cp.course_id = c.id` and asserts both the ID and the natural course name match before any row is updated.
3. **Unique Constraint Guarantee**: `uq_course_version UNIQUE (course_id, version)` ensures each `UPDATE ... WHERE course_id = X AND version = '1.0'` uniquely addresses at most one record.
4. **Row-Count Assertions**: Each of the 5 updates independently asserts `ROW_COUNT() = 1`, aborting immediately if 0 or >1 rows are affected.

---

## 5. Complete Proposed Migration SQL (`V14`)

*(Byte-for-byte identical to preserved artifact `scratch/tested_V14__clean_pilot_course_profile_provenance.sql` with SHA-256 `32df57137838d2d73dab23513dd1e7bf4b181e6701ec89fda4ba8ad1a6f66c0e`)*

```sql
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
```

---

## 6. Preconditions and Postconditions

### 6.1 Preconditions
- Flyway schema version is at least 13 (`V13__add_v2_recommendations.sql`).
- Exactly 5 courses with IDs 1 to 5 exist with matching names.
- Exactly 5 course profiles with `course_id IN (1..5)`, `version = '1.0'`, `status = 'REVIEW'`, and `source = 'EXPERT_BASELINE'` exist.
- Each profile contains the synthetic seed markers `"author":"Pilot Data Migration"` and `"reviewer":"Expert Baseline Setup"`.

### 6.2 Postconditions
- Exactly 5 course profiles have normalized `provenance_metadata_json` with canonical fields (`primaryReviewerId = null`, `secondaryReviewerId = null`, `evidenceMatrixReferences = []`, `reviewDecision = null`, `previousReviews = []`).
- Baseline rationales are 100% preserved.
- All weight vectors and study pairs remain 100% unaltered.
- The temporary stored procedure `clean_pilot_course_profile_provenance` is completely removed.

---

## 7. Safety Invariants & Application Protection

- **Migration Placed in App Code**: `backend/src/main/resources/db/migration/V14__clean_pilot_course_profile_provenance.sql` has been **placed** from the exact tested artifact (`tested_V14__clean_pilot_course_profile_provenance.sql`).
- **Cryptographic Hash Verified**: Destination file SHA-256 is exactly `32df57137838d2d73dab23513dd1e7bf4b181e6701ec89fda4ba8ad1a6f66c0e` (8,418 bytes).
- **Existing Migrations Untouched**: Migrations `V1` through `V13` remain unmodified.
- **Application Code Untouched**: Zero Java entities, services, controllers, or configurations were modified.
- **No Live Application Database Migrated**: The live application database `edupath_ai` has **not been migrated** and Spring Boot was **not started**.
- **No Weights or Business Logic Modified**: All 12 Interest, 5 Aptitude, 6 RIASEC, 5 Study pairs, and 4 Situational weight vectors remain 100% intact.

---

## 8. Phase 2F-32 Placement Confirmation

- **Destination Path**: [`backend/src/main/resources/db/migration/V14__clean_pilot_course_profile_provenance.sql`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/resources/db/migration/V14__clean_pilot_course_profile_provenance.sql)
- **Source Artifact**: [`scratch/tested_V14__clean_pilot_course_profile_provenance.sql`](file:///C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/tested_V14__clean_pilot_course_profile_provenance.sql)
- **SHA-256 Digest**: `32df57137838d2d73dab23513dd1e7bf4b181e6701ec89fda4ba8ad1a6f66c0e`
- **File Size**: `8,418` bytes
- **Line Count**: `138` lines
- **Line Endings**: Unix LF (`\n`)

---

## 9. Final Status Conclusion

```
V14 FILE PLACED — APPLICATION DATABASE NOT MIGRATED
```

