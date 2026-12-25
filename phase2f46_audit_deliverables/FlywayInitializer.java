import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;

public class FlywayInitializer {

    private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/edupath_ai?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    private static final String TARGET_DB = "edupath_ai";

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   PHASE 2F-35: STEPS 2-6 — CONTROLLED FRESH INITIALIZATION & VERIFICATION");
        System.out.println("================================================================================");

        // Read credentials safely from application-dev.yml
        String user = "root";
        String pass = "";
        Path devYml = Paths.get("EduPath-Ai-main/backend/src/main/resources/application-dev.yml");
        if (!Files.exists(devYml)) {
            devYml = Paths.get("backend/src/main/resources/application-dev.yml");
        }

        try {
            List<String> lines = Files.readAllLines(devYml);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.startsWith("username:")) {
                    user = trimmed.substring(9).trim();
                } else if (trimmed.startsWith("password:")) {
                    pass = trimmed.substring(9).trim();
                }
            }
        } catch (Exception e) {
            System.err.println("Failed reading config: " + e.getMessage());
            System.exit(1);
        }

        Path migrationDir = Paths.get("EduPath-Ai-main/backend/src/main/resources/db/migration");
        if (!Files.exists(migrationDir)) {
            migrationDir = Paths.get("backend/src/main/resources/db/migration");
        }
        System.out.println("Migration Location: " + migrationDir.toAbsolutePath());

        // Step 2: Initialize via Flyway
        System.out.println("\n--- Step 2: Executing Flyway migrate() ---");
        try {
            Flyway flyway = Flyway.configure()
                .dataSource(DB_URL, user, pass)
                .locations("filesystem:" + migrationDir.toString().replace('\\', '/'))
                .baselineOnMigrate(true)
                .validateOnMigrate(true)
                .cleanDisabled(true)
                .load();

            MigrateResult result = flyway.migrate();
            System.out.println("Flyway Execution Success: " + result.success);
            System.out.println("Initial Schema Version:   " + result.initialSchemaVersion);
            System.out.println("Target Schema Version:    " + result.targetSchemaVersion);
            System.out.println("Migrations Executed:      " + result.migrationsExecuted);

            if (!result.success) {
                System.err.println("FATAL: Flyway migration reported failure!");
                System.exit(1);
            }
        } catch (Exception e) {
            System.err.println("FATAL ERROR during Flyway migration: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

        // Connection for read-only verification
        try (Connection conn = DriverManager.getConnection(DB_URL, user, pass)) {
            conn.setReadOnly(true);

            // Step 3: Verify Flyway Schema History
            System.out.println("\n--- Step 3: Inspecting flyway_schema_history ---");
            System.out.printf("%-6s | %-10s | %-42s | %-12s | %-10s | %-8s%n", "Rank", "Version", "Description", "Checksum", "Time (ms)", "Success");
            System.out.println("---------------------------------------------------------------------------------------------------------");

            int appliedCount = 0;
            boolean allSuccess = true;
            boolean v14Found = false;

            try (Statement s = conn.createStatement();
                 ResultSet rs = s.executeQuery("SELECT installed_rank, version, description, checksum, execution_time, success FROM flyway_schema_history ORDER BY installed_rank")) {
                while (rs.next()) {
                    appliedCount++;
                    int rank = rs.getInt("installed_rank");
                    String ver = rs.getString("version");
                    String desc = rs.getString("description");
                    int checksum = rs.getInt("checksum");
                    int time = rs.getInt("execution_time");
                    boolean succ = rs.getBoolean("success");

                    if (!succ) allSuccess = false;
                    if ("14".equals(ver)) v14Found = true;

                    System.out.printf("%-6d | %-10s | %-42s | %-12d | %-10d | %-8s%n", rank, ver, desc, checksum, time, succ);
                }
            }

            System.out.println("Total Migrations Recorded: " + appliedCount + " (Expected: 14)");
            System.out.println("All Migrations Successful: " + allSuccess);
            System.out.println("V14 Applied Successfully:  " + v14Found);

            if (appliedCount != 14 || !allSuccess || !v14Found) {
                System.err.println("FATAL: Flyway schema history verification failed!");
                System.exit(1);
            }

            // Step 4: Verify Schema
            System.out.println("\n--- Step 4: Verifying Database Schema ---");
            List<String> expectedTables = Arrays.asList(
                "students",
                "questions",
                "quiz_sessions",
                "answers",
                "recommendations",
                "feature_snapshots",
                "rule_versions",
                "recommendation_rules",
                "student_feedbacks",
                "feedback_analysis",
                "recommendation_audit_logs",
                "courses",
                "course_career_pathways",
                "course_profiles",
                "v2_recommendations",
                "flyway_schema_history"
            );

            Set<String> actualTables = new HashSet<>();
            try (Statement s = conn.createStatement();
                 ResultSet rs = s.executeQuery("SHOW TABLES")) {
                while (rs.next()) {
                    actualTables.add(rs.getString(1).toLowerCase());
                }
            }

            for (String t : expectedTables) {
                boolean found = actualTables.contains(t.toLowerCase());
                System.out.println("Table '" + t + "': " + (found ? "VERIFIED" : "MISSING"));
                if (!found) {
                    System.err.println("FATAL: Missing expected table: " + t);
                    System.exit(1);
                }
            }

            // Verify constraints on course_profiles
            System.out.println("\nVerifying constraints on course_profiles:");
            try (Statement s = conn.createStatement();
                 ResultSet rs = s.executeQuery("SHOW CREATE TABLE course_profiles")) {
                if (rs.next()) {
                    String ddl = rs.getString(2);
                    boolean hasFk = ddl.contains("fk_profile_course");
                    boolean hasUqVer = ddl.contains("uq_course_version");
                    boolean hasUqActive = ddl.contains("uq_active_course");
                    System.out.println(" - fk_profile_course: " + (hasFk ? "VERIFIED" : "MISSING"));
                    System.out.println(" - uq_course_version: " + (hasUqVer ? "VERIFIED" : "MISSING"));
                    System.out.println(" - uq_active_course:  " + (hasUqActive ? "VERIFIED" : "MISSING"));
                }
            }

            // Step 5 & 6: Verify 5 pilot profiles
            System.out.println("\n--- Step 5 & 6: Verifying Five Pilot CourseProfiles & V14 Normalization ---");
            String profileQuery = 
                "SELECT c.id AS course_id, c.name AS course_name, cp.id AS profile_id, cp.version, cp.status, cp.source, " +
                "cp.interest_weights_json, cp.aptitude_weights_json, cp.riasec_weights_json, cp.study_weights_json, cp.situational_weights_json, " +
                "cp.provenance_metadata_json " +
                "FROM course_profiles cp " +
                "JOIN courses c ON cp.course_id = c.id " +
                "WHERE cp.course_id IN (1, 2, 3, 4, 5) " +
                "ORDER BY cp.course_id";

            int verifiedProfiles = 0;
            try (Statement s = conn.createStatement();
                 ResultSet rs = s.executeQuery(profileQuery)) {
                while (rs.next()) {
                    verifiedProfiles++;
                    int cid = rs.getInt("course_id");
                    String cname = rs.getString("course_name");
                    long pid = rs.getLong("profile_id");
                    String ver = rs.getString("version");
                    String status = rs.getString("status");
                    String source = rs.getString("source");
                    String prov = rs.getString("provenance_metadata_json");

                    boolean statusOk = "REVIEW".equals(status);
                    boolean sourceOk = "EXPERT_BASELINE".equals(source);
                    boolean versionOk = "1.0".equals(ver);
                    boolean hasPrimaryReviewerNull = prov.contains("\"primaryReviewerId\":null");
                    boolean hasSecondaryReviewerNull = prov.contains("\"secondaryReviewerId\":null");
                    boolean hasEvMat = prov.contains("\"evidenceMatrixReferences\":[]");
                    boolean hasPrevReviews = prov.contains("\"previousReviews\":[]");
                    boolean hasDecisionNull = prov.contains("\"reviewDecision\":null");
                    boolean hasReviewedAtNull = prov.contains("\"reviewedAt\":null");
                    boolean hasValidatedAtNull = prov.contains("\"validatedAt\":null");
                    boolean noAuthorMarker = !prov.contains("\"author\":\"Pilot Data Migration\"");
                    boolean noReviewerMarker = !prov.contains("\"reviewer\":\"Expert Baseline Setup\"");
                    boolean hasRationale = prov.contains("\"relevanceJustifications\":");

                    boolean allChecksPass = statusOk && sourceOk && versionOk && hasPrimaryReviewerNull 
                        && hasSecondaryReviewerNull && hasEvMat && hasPrevReviews && hasDecisionNull 
                        && hasReviewedAtNull && hasValidatedAtNull && noAuthorMarker && noReviewerMarker && hasRationale;

                    System.out.println("================================================================================");
                    System.out.println("Course ID " + cid + ": " + cname + " (Profile ID: " + pid + ")");
                    System.out.println("Version:             " + ver + " (Expected: 1.0) -> " + versionOk);
                    System.out.println("Status:              " + status + " (Expected: REVIEW) -> " + statusOk);
                    System.out.println("Source:              " + source + " (Expected: EXPERT_BASELINE) -> " + sourceOk);
                    System.out.println("Canonical Schema:    " + (hasPrimaryReviewerNull && hasSecondaryReviewerNull && hasEvMat && hasPrevReviews));
                    System.out.println("Review Timestamps:   null -> " + (hasReviewedAtNull && hasValidatedAtNull));
                    System.out.println("Review Decision:     null -> " + hasDecisionNull);
                    System.out.println("Synthetic Markers:   ABSENT -> " + (noAuthorMarker && noReviewerMarker));
                    System.out.println("Rationale Preserved: PRESENT -> " + hasRationale);
                    System.out.println("Provenance JSON:     " + prov);
                    System.out.println("Profile State:       " + (allChecksPass ? "VERIFIED CLEAN" : "FAILED"));

                    if (!allChecksPass) {
                        System.err.println("FATAL: Profile verification failed for course " + cid);
                        System.exit(1);
                    }
                }
            }

            System.out.println("\nTotal Profiles Verified: " + verifiedProfiles + " / 5");

            // Verify no active profiles exist
            try (Statement s = conn.createStatement();
                 ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM course_profiles WHERE status = 'ACTIVE'")) {
                if (rs.next()) {
                    int activeCount = rs.getInt(1);
                    System.out.println("Active Profiles Count: " + activeCount + " (Expected: 0) -> " + (activeCount == 0 ? "VERIFIED" : "UNEXPECTED ACTIVE PROFILE"));
                    if (activeCount != 0) {
                        System.err.println("FATAL: Unexpected active profile detected!");
                        System.exit(1);
                    }
                }
            }

            // Verify no legacy unnormalized profiles exist
            try (Statement s = conn.createStatement();
                 ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM course_profiles WHERE provenance_metadata_json LIKE '%Pilot Data Migration%' OR provenance_metadata_json LIKE '%Expert Baseline Setup%'")) {
                if (rs.next()) {
                    int legacyCount = rs.getInt(1);
                    System.out.println("Legacy Synthetic Markers Remaining: " + legacyCount + " (Expected: 0) -> " + (legacyCount == 0 ? "VERIFIED CLEAN" : "LEGACY MARKERS REMAIN"));
                    if (legacyCount != 0) {
                        System.err.println("FATAL: Legacy markers still present in database!");
                        System.exit(1);
                    }
                }
            }

            System.out.println("\n>>> ALL PHASE 2F-35 VERIFICATION CHECKS PASSED SUCCESSFULLY <<<");

        } catch (Exception e) {
            System.err.println("FATAL ERROR during verification: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
