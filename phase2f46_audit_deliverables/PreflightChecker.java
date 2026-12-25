import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.sql.*;
import java.util.*;

public class PreflightChecker {

    private static final String SERVER_URL = "jdbc:mysql://127.0.0.1:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    private static final String TARGET_DB = "edupath_ai";
    private static final String EXPECTED_V14_HASH = "32df57137838d2d73dab23513dd1e7bf4b181e6701ec89fda4ba8ad1a6f66c0e";

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   PHASE 2F-35: STEP 1 — PREFLIGHT CHECKS");
        System.out.println("================================================================================");

        boolean passed = true;

        // 1. Check application-dev.yml config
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
                if (trimmed.startsWith("url:")) {
                    System.out.println("[Config] URL:      " + trimmed.substring(4).trim());
                } else if (trimmed.startsWith("username:")) {
                    user = trimmed.substring(9).trim();
                    System.out.println("[Config] Username: " + user);
                } else if (trimmed.startsWith("password:")) {
                    pass = trimmed.substring(9).trim();
                    System.out.println("[Config] Password: [PROTECTED / MASKED]");
                }
            }
        } catch (Exception e) {
            System.err.println("Failed reading config: " + e.getMessage());
            passed = false;
        }

        // 2. Check MySQL connection and database non-existence
        System.out.println("\n[Server & Target Database Check]");
        try (Connection conn = DriverManager.getConnection(SERVER_URL, user, pass)) {
            System.out.println("MySQL Connection: SUCCESS (127.0.0.1:3306)");

            boolean exists = false;
            try (Statement s = conn.createStatement();
                 ResultSet rs = s.executeQuery("SHOW DATABASES LIKE '" + TARGET_DB + "'")) {
                if (rs.next()) {
                    exists = true;
                }
            }

            if (exists) {
                System.err.println("FATAL PREFLIGHT ERROR: Target database '" + TARGET_DB + "' already exists! Aborting immediately.");
                System.exit(1);
            } else {
                System.out.println("Confirmed: Target database '" + TARGET_DB + "' DOES NOT EXIST.");
            }

            // Check privileges
            System.out.println("\n[Privileges Check]");
            try (Statement s = conn.createStatement();
                 ResultSet rs = s.executeQuery("SHOW GRANTS FOR CURRENT_USER()")) {
                boolean hasPriv = false;
                while (rs.next()) {
                    String grant = rs.getString(1);
                    System.out.println("Grant: " + grant);
                    if (grant.contains("ALL PRIVILEGES") || grant.contains("CREATE")) {
                        hasPriv = true;
                    }
                }
                if (hasPriv) {
                    System.out.println("Database Creation Privilege: CONFIRMED");
                } else {
                    System.err.println("WARNING: Explicit CREATE privilege not seen in grants.");
                }
            }

        } catch (Exception e) {
            System.err.println("Failed connecting to MySQL server: " + e.getMessage());
            passed = false;
        }

        // 3. Verify migration directory files
        System.out.println("\n[Migration Files Check]");
        Path migrationDir = Paths.get("EduPath-Ai-main/backend/src/main/resources/db/migration");
        if (!Files.exists(migrationDir)) {
            migrationDir = Paths.get("backend/src/main/resources/db/migration");
        }

        List<String> expectedMigrations = Arrays.asList(
            "V1__init_schema.sql",
            "V2__add_riasec_code.sql",
            "V3__v3_question_bank_migration.sql",
            "V4__feedback_driven_schema.sql",
            "V5__backend_refinement_schema.sql",
            "V6__fix_question_type_enum.sql",
            "V7__seed_v3_questions.sql",
            "V8__v2_university_schema_update.sql",
            "V9__seed_v2_university_questions.sql",
            "V10__add_course_profiles.sql",
            "V11__seed_pilot_course_profiles.sql",
            "V12__add_role_to_students.sql",
            "V13__add_v2_recommendations.sql",
            "V14__clean_pilot_course_profile_provenance.sql"
        );

        for (String m : expectedMigrations) {
            Path p = migrationDir.resolve(m);
            if (!Files.exists(p)) {
                System.err.println("MISSING EXPECTED MIGRATION: " + m);
                passed = false;
            } else {
                System.out.println("Found: " + m + " (" + p.toFile().length() + " bytes)");
            }
        }

        // 4. Verify V14 hash
        System.out.println("\n[V14 Hash Verification]");
        Path v14Path = migrationDir.resolve("V14__clean_pilot_course_profile_provenance.sql");
        try {
            byte[] bytes = Files.readAllBytes(v14Path);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(bytes);
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            String actualHash = sb.toString();
            System.out.println("Actual V14 SHA-256:   " + actualHash);
            System.out.println("Expected V14 SHA-256: " + EXPECTED_V14_HASH);
            if (EXPECTED_V14_HASH.equalsIgnoreCase(actualHash)) {
                System.out.println("V14 SHA-256 Match: CONFIRMED");
            } else {
                System.err.println("FATAL ERROR: V14 SHA-256 hash mismatch!");
                passed = false;
            }
        } catch (Exception e) {
            System.err.println("Error reading V14: " + e.getMessage());
            passed = false;
        }

        if (passed) {
            System.out.println("\n>>> ALL PREFLIGHT CHECKS PASSED SUCCESSFULLY <<<");
        } else {
            System.err.println("\n>>> PREFLIGHT CHECKS FAILED <<<");
            System.exit(1);
        }
    }
}
