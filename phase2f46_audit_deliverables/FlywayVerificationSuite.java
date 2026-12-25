import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.flywaydb.core.api.output.MigrateResult;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.sql.*;

public class FlywayVerificationSuite {

    private static final String DB_URL_BASE = "jdbc:mysql://127.0.0.1:3306/?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String TEST_DB = "edupath_flyway_test";
    private static final String TEST_DB_URL = "jdbc:mysql://127.0.0.1:3306/" + TEST_DB + "?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "groot";

    private static final String SOURCE_MIGRATIONS_DIR = "EduPath-Ai-main/backend/src/main/resources/db/migration";
    private static final Path CANONICAL_V14_PATH = Paths.get("C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/V14__clean_pilot_course_profile_provenance.sql");
    private static final Path PRESERVED_ARTIFACT_PATH = Paths.get("C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/tested_V14__clean_pilot_course_profile_provenance.sql");

    public static void main(String[] args) throws Exception {
        System.out.println("================================================================================");
        System.out.println("   PHASE 2F-31: EXACT FLYWAY MIGRATION ARTIFACT INTEGRITY VERIFICATION");
        System.out.println("================================================================================");

        // Read canonical V14 from disk
        byte[] canonicalBytes = Files.readAllBytes(CANONICAL_V14_PATH);
        String expectedHash = computeSha256(canonicalBytes);
        System.out.println("Canonical V14 Artifact Path: " + CANONICAL_V14_PATH);
        System.out.println("Canonical V14 Byte Count:    " + canonicalBytes.length);
        System.out.println("Canonical V14 SHA-256 Hash:  " + expectedHash);

        try (Connection rootConn = DriverManager.getConnection(DB_URL_BASE, USER, PASS);
             Statement st = rootConn.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT VERSION()");
            if (rs.next()) {
                System.out.println("Active MySQL Engine Version: " + rs.getString(1));
            }
        }
        System.out.println("Active Flyway Library Version: 9.22.3 (org.flywaydb.core.Flyway)");
        System.out.println();

        // 1. Successful migration test using exact physical file from disk
        testScenario1_ExactPhysicalFileExecution(expectedHash);

        // Preserve the artifact in permanent scratch location
        Files.copy(CANONICAL_V14_PATH, PRESERVED_ARTIFACT_PATH, StandardCopyOption.REPLACE_EXISTING);
        byte[] preservedBytes = Files.readAllBytes(PRESERVED_ARTIFACT_PATH);
        String preservedHash = computeSha256(preservedBytes);
        System.out.println("Preserved Artifact Path:     " + PRESERVED_ARTIFACT_PATH);
        System.out.println("Preserved Artifact Hash:     " + preservedHash);

        if (!expectedHash.equals(preservedHash)) {
            throw new RuntimeException("CRITICAL ERROR: Preserved artifact hash mismatch!");
        }
        System.out.println(">>> ARTIFACT INTEGRITY VERIFIED: Preserved artifact hash matches exact executed file 100%!");

        System.out.println("\n================================================================================");
        System.out.println("   PHASE 2F-31 ARTIFACT INTEGRITY VERIFICATION COMPLETED SUCCESSFULLY!");
        System.out.println("================================================================================");

        dropTestDb();
    }

    private static String computeSha256(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data);
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private static void resetDatabase() throws Exception {
        dropTestDb();
        try (Connection rootConn = DriverManager.getConnection(DB_URL_BASE, USER, PASS);
             Statement st = rootConn.createStatement()) {
            st.execute("CREATE DATABASE " + TEST_DB + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;");
        }
    }

    private static void dropTestDb() throws Exception {
        try (Connection rootConn = DriverManager.getConnection(DB_URL_BASE, USER, PASS);
             Statement st = rootConn.createStatement()) {
            st.execute("DROP DATABASE IF EXISTS " + TEST_DB + ";");
        }
    }

    private static Path prepareMigrationDirectory(boolean includeV14) throws Exception {
        Path tempDir = Files.createTempDirectory("flyway_exact_test_");
        File sourceDir = new File(SOURCE_MIGRATIONS_DIR);
        File[] files = sourceDir.listFiles((dir, name) -> name.endsWith(".sql"));
        if (files != null) {
            for (File f : files) {
                Files.copy(f.toPath(), tempDir.resolve(f.getName()), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        if (includeV14) {
            // Copy exact canonical file from disk
            Files.copy(CANONICAL_V14_PATH, tempDir.resolve("V14__clean_pilot_course_profile_provenance.sql"), StandardCopyOption.REPLACE_EXISTING);
        }
        return tempDir;
    }

    private static void testScenario1_ExactPhysicalFileExecution(String expectedHash) throws Exception {
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("EXECUTING FLYWAY MIGRATION USING EXACT PHYSICAL V14 FILE FROM DISK");
        System.out.println("--------------------------------------------------------------------------------");
        resetDatabase();
        Path migDir = prepareMigrationDirectory(true);
        Path targetV14 = migDir.resolve("V14__clean_pilot_course_profile_provenance.sql");

        byte[] executedBytes = Files.readAllBytes(targetV14);
        String executedHash = computeSha256(executedBytes);
        System.out.println("Executed V14 File Path: " + targetV14);
        System.out.println("Executed V14 SHA-256:   " + executedHash);

        if (!expectedHash.equals(executedHash)) {
            throw new RuntimeException("CRITICAL ERROR: Executed file hash does not match canonical V14!");
        }

        Flyway flyway = Flyway.configure()
                .dataSource(TEST_DB_URL, USER, PASS)
                .locations("filesystem:" + migDir.toAbsolutePath().toString())
                .load();

        MigrateResult result = flyway.migrate();
        System.out.println("Flyway execution result: " + result.migrationsExecuted + " migrations executed successfully.");

        try (Connection conn = DriverManager.getConnection(TEST_DB_URL, USER, PASS);
             Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM course_profiles WHERE provenance_metadata_json LIKE '%\"primaryReviewerId\":null%';");
            rs.next();
            int normalizedCount = rs.getInt(1);
            System.out.println("Normalized profiles count: " + normalizedCount + " (Expected: 5)");

            rs = st.executeQuery("SELECT COUNT(*) FROM course_profiles WHERE provenance_metadata_json LIKE '%Pilot Data Migration%';");
            rs.next();
            int legacyCount = rs.getInt(1);
            System.out.println("Legacy unnormalized profiles remaining: " + legacyCount + " (Expected: 0)");

            if (normalizedCount == 5 && legacyCount == 0) {
                System.out.println(">>> RESULT: PASSED (Exact physical file executed by Flyway and normalized 5 rows)\n");
            } else {
                throw new RuntimeException("Assertion failed for physical file execution!");
            }
        }
    }
}
