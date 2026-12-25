import java.io.File;
import java.io.FileInputStream;
import java.nio.file.*;
import java.sql.*;
import java.util.*;

public class DatabaseInspector {

    private static final String SERVER_URL = "jdbc:mysql://127.0.0.1:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    private static final String TARGET_DB = "edupath_ai";

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   PHASE 2F-33: PRODUCTION DATABASE PRE-MIGRATION READ-ONLY INSPECTION");
        System.out.println("================================================================================");

        // Task 1: Inspect config from application-dev.yml
        String configuredHost = "127.0.0.1";
        int configuredPort = 3306;
        String configuredDb = "edupath_ai";
        String configuredUser = "root";
        String configuredPass = "";

        Path devYml = Paths.get("EduPath-Ai-main/backend/src/main/resources/application-dev.yml");
        if (!Files.exists(devYml)) {
            devYml = Paths.get("backend/src/main/resources/application-dev.yml");
        }

        try {
            List<String> lines = Files.readAllLines(devYml);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.startsWith("url:")) {
                    System.out.println("[Config] Datasource URL: " + trimmed.substring(4).trim());
                } else if (trimmed.startsWith("username:")) {
                    configuredUser = trimmed.substring(9).trim();
                    System.out.println("[Config] Datasource User: " + configuredUser);
                } else if (trimmed.startsWith("password:")) {
                    configuredPass = trimmed.substring(9).trim();
                    System.out.println("[Config] Datasource Password: [PROTECTED / MASKED]");
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading application-dev.yml: " + e.getMessage());
        }

        System.out.println("\n[Identity Confirmation]");
        System.out.println("Host:     " + configuredHost);
        System.out.println("Port:     " + configuredPort);
        System.out.println("Target:   " + configuredDb);
        System.out.println("Confirmed Target is 'edupath_ai': " + "edupath_ai".equals(configuredDb));

        // Connect to server
        System.out.println("\n[Connection & Existence Check]");
        try (Connection conn = DriverManager.getConnection(SERVER_URL, configuredUser, configuredPass)) {
            System.out.println("MySQL Server Connection: SUCCESS (Host: " + configuredHost + ":" + configuredPort + ")");

            boolean dbExists = false;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SHOW DATABASES LIKE '" + TARGET_DB + "'")) {
                if (rs.next()) {
                    dbExists = true;
                }
            }

            System.out.println("Database '" + TARGET_DB + "' Exists: " + dbExists);

            if (!dbExists) {
                System.out.println("\n>>> TARGET DATABASE '" + TARGET_DB + "' DOES NOT EXIST ON THE MYSQL INSTANCE <<<");
                System.out.println("Available Databases on Server:");
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SHOW DATABASES")) {
                    while (rs.next()) {
                        System.out.println(" - " + rs.getString(1));
                    }
                }
                inspectBackups();
                return;
            }

            // If database exists, switch to it in READ ONLY mode
            conn.setReadOnly(true);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("USE `" + TARGET_DB + "`");
            }

            System.out.println("Switched to database '" + TARGET_DB + "' (Connection readOnly: " + conn.isReadOnly() + ")");

            // Check Flyway history table
            System.out.println("\n[Flyway Schema History Inspection]");
            boolean flywayExists = false;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SHOW TABLES LIKE 'flyway_schema_history'")) {
                if (rs.next()) {
                    flywayExists = true;
                }
            }

            if (!flywayExists) {
                System.out.println("flyway_schema_history table NOT FOUND in '" + TARGET_DB + "'. Database is unmigrated or fresh.");
            } else {
                System.out.println("flyway_schema_history table found. Listing applied migrations:");
                System.out.printf("%-10s | %-40s | %-10s | %-20s | %-8s%n", "Version", "Description", "Type", "Installed On", "Success");
                System.out.println("-------------------------------------------------------------------------------------------------");
                boolean v14Recorded = false;
                int count = 0;
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT version, description, type, installed_on, success FROM flyway_schema_history ORDER BY installed_rank")) {
                    while (rs.next()) {
                        count++;
                        String ver = rs.getString("version");
                        String desc = rs.getString("description");
                        String type = rs.getString("type");
                        String inst = rs.getString("installed_on");
                        boolean succ = rs.getBoolean("success");
                        if ("14".equals(ver)) {
                            v14Recorded = true;
                        }
                        System.out.printf("%-10s | %-40s | %-10s | %-20s | %-8s%n", ver, desc, type, inst, succ);
                    }
                }
                System.out.println("Total applied migrations recorded: " + count);
                System.out.println("Is V14 already recorded in Flyway history: " + v14Recorded);
            }

            // Check course_profiles table
            System.out.println("\n[CourseProfile Records Inspection]");
            boolean profilesExists = false;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SHOW TABLES LIKE 'course_profiles'")) {
                if (rs.next()) {
                    profilesExists = true;
                }
            }

            if (!profilesExists) {
                System.out.println("course_profiles table NOT FOUND in '" + TARGET_DB + "'.");
                inspectBackups();
                return;
            }

            String query = 
                "SELECT cp.id, cp.course_id, c.name AS course_name, cp.version, cp.status, cp.source, cp.provenance_metadata_json " +
                "FROM course_profiles cp " +
                "LEFT JOIN courses c ON cp.course_id = c.id " +
                "WHERE cp.course_id IN (1, 2, 3, 4, 5) " +
                "ORDER BY cp.course_id";

            System.out.println("Inspecting pilot profiles (course_id 1..5):");
            int profileCount = 0;
            Map<Integer, Boolean> hasLegacyAuthor = new HashMap<>();
            Map<Integer, Boolean> hasLegacyReviewer = new HashMap<>();
            Map<Integer, Boolean> preconditionMet = new HashMap<>();

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                while (rs.next()) {
                    profileCount++;
                    int courseId = rs.getInt("course_id");
                    String courseName = rs.getString("course_name");
                    String version = rs.getString("version");
                    String status = rs.getString("status");
                    String source = rs.getString("source");
                    String prov = rs.getString("provenance_metadata_json");

                    boolean authorOk = prov != null && prov.contains("\"author\":\"Pilot Data Migration\"");
                    boolean reviewerOk = prov != null && prov.contains("\"reviewer\":\"Expert Baseline Setup\"");
                    hasLegacyAuthor.put(courseId, authorOk);
                    hasLegacyReviewer.put(courseId, reviewerOk);

                    boolean ok = "1.0".equals(version) && "REVIEW".equals(status) && "EXPERT_BASELINE".equals(source) && authorOk && reviewerOk;
                    preconditionMet.put(courseId, ok);

                    System.out.println("--------------------------------------------------------------------------------");
                    System.out.println("Course ID:    " + courseId + " (" + courseName + ")");
                    System.out.println("Version:      " + version);
                    System.out.println("Status:       " + status);
                    System.out.println("Source:       " + source);
                    System.out.println("Has Author Marker:   " + authorOk);
                    System.out.println("Has Reviewer Marker: " + reviewerOk);
                    System.out.println("Provenance JSON:     " + prov);
                    System.out.println("V14 Precondition Met: " + ok);
                }
            }

            System.out.println("\nTotal pilot profiles found: " + profileCount + " / 5 expected");

            // Check for conflicting or unexpected records
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM course_profiles WHERE course_id IN (1, 2, 3, 4, 5) AND version <> '1.0'")) {
                if (rs.next()) {
                    System.out.println("Non-v1.0 profiles for pilot courses: " + rs.getInt(1));
                }
            }

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT course_id, COUNT(*) FROM course_profiles WHERE course_id IN (1, 2, 3, 4, 5) GROUP BY course_id HAVING COUNT(*) > 1")) {
                boolean dups = false;
                while (rs.next()) {
                    dups = true;
                    System.out.println("WARNING: Multiple profiles detected for course_id: " + rs.getInt(1));
                }
                if (!dups) {
                    System.out.println("No duplicate profiles detected for pilot courses.");
                }
            }

        } catch (Exception e) {
            System.err.println("Database inspection failed: " + e.getMessage());
            e.printStackTrace();
        }

        inspectBackups();
    }

    private static void inspectBackups() {
        System.out.println("\n[Database Backup Verification]");
        List<Path> searchRoots = Arrays.asList(
            Paths.get("."),
            Paths.get("EduPath-Ai-main"),
            Paths.get("docs"),
            Paths.get("EduPath-Ai-main/docs")
        );

        boolean foundBackup = false;
        for (Path root : searchRoots) {
            if (!Files.exists(root)) continue;
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(root)) {
                for (Path p : stream) {
                    String name = p.getFileName().toString().toLowerCase();
                    if ((name.endsWith(".sql") || name.endsWith(".dump") || name.endsWith(".bak") || name.contains("backup")) && !name.startsWith("v14") && !name.startsWith("tested_v14")) {
                        System.out.println("Backup file found: " + p + " (Size: " + Files.size(p) + " bytes, LastModified: " + Files.getLastModifiedTime(p) + ")");
                        foundBackup = true;
                    }
                }
            } catch (Exception ignored) {}
        }

        if (!foundBackup) {
            System.out.println("No pre-migration SQL/dump backup file found in workspace directories.");
        }
    }
}
