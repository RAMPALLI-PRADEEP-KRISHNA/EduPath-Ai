import java.nio.file.*;
import java.security.MessageDigest;
import java.sql.*;
import java.util.List;

public class CheckDb {
    public static void main(String[] args) throws Exception {
        String user = "root";
        String pass = "";
        Path devYml = Paths.get("backend/src/main/resources/application-dev.yml");
        if (!Files.exists(devYml)) {
            devYml = Paths.get("EduPath-Ai-main/backend/src/main/resources/application-dev.yml");
        }
        for (String line : Files.readAllLines(devYml)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("username:")) user = trimmed.substring(9).trim();
            else if (trimmed.startsWith("password:")) pass = trimmed.substring(9).trim();
        }

        String url = "jdbc:mysql://127.0.0.1:3306/edupath_ai?useSSL=false&allowPublicKeyRetrieval=true";
        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            System.out.println("--- Flyway Schema History ---");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT installed_rank, version, description, type, script, success FROM flyway_schema_history ORDER BY installed_rank")) {
                int count = 0;
                while (rs.next()) {
                    count++;
                    System.out.println("Rank " + rs.getInt("installed_rank") + ": V" + rs.getString("version") + 
                                       " - " + rs.getString("description") + " (success=" + rs.getBoolean("success") + ")");
                }
                System.out.println("Total flyway migrations: " + count);
            }

            System.out.println("\n--- Course Profiles ---");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, course_id, status, version, source, interest_weights_json, aptitude_weights_json, riasec_weights_json, study_weights_json, situational_weights_json FROM course_profiles ORDER BY id")) {
                int activeCount = 0;
                while (rs.next()) {
                    String status = rs.getString("status");
                    if ("ACTIVE".equalsIgnoreCase(status)) activeCount++;
                    
                    String allWeights = rs.getString("interest_weights_json") + 
                                       rs.getString("aptitude_weights_json") + 
                                       rs.getString("riasec_weights_json") + 
                                       rs.getString("study_weights_json") + 
                                       rs.getString("situational_weights_json");
                    MessageDigest md = MessageDigest.getInstance("SHA-256");
                    byte[] hashBytes = md.digest(allWeights.getBytes("UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    for (byte b : hashBytes) sb.append(String.format("%02x", b));

                    System.out.println("ID=" + rs.getLong("id") + 
                                       ", CourseID=" + rs.getLong("course_id") + 
                                       ", Status=" + status + 
                                       ", Version=" + rs.getString("version") + 
                                       ", Source=" + rs.getString("source") + 
                                       ", WeightsSHA256=" + sb.substring(0, 16) + "...");
                }
                System.out.println("Active profiles count: " + activeCount);
            }
        }
    }
}
