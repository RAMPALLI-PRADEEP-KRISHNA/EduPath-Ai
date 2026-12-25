import java.sql.*;
import java.security.MessageDigest;

public class VerifyIntegrity {
    public static void main(String[] args) {
        String url = "jdbc:mysql://127.0.0.1:3306/edupath_ai?useSSL=false&allowPublicKeyRetrieval=true";
        String user = "root";
        String pass = "groot";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            System.out.println("Connected to MySQL edupath_ai successfully.");

            // 1. Flyway schema history
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank")) {
                int count = 0;
                boolean allSuccess = true;
                while (rs.next()) {
                    count++;
                    boolean s = rs.getBoolean("success");
                    if (!s) allSuccess = false;
                }
                System.out.println("Flyway Migrations Count: " + count + ", All Successful: " + allSuccess);
            }

            // 2. Course Profiles
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT status, count(*) as cnt FROM course_profiles GROUP BY status")) {
                System.out.println("Course Profiles by Status:");
                while (rs.next()) {
                    System.out.println("  - Status: " + rs.getString("status") + ", Count: " + rs.getInt("cnt"));
                }
            }

            // 3. Check individual pilot profiles
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, course_id, status, version, source FROM course_profiles ORDER BY id")) {
                System.out.println("Pilot Profiles Integrity:");
                while (rs.next()) {
                    long id = rs.getLong("id");
                    long cid = rs.getLong("course_id");
                    String status = rs.getString("status");
                    String ver = rs.getString("version");
                    String source = rs.getString("source");
                    System.out.println("  - Profile ID " + id + " (Course " + cid + "): status=" + status + ", version=" + ver + ", source=" + source);
                }
            }

            // 4. Verify test records in students, quiz_sessions, answers, feature_snapshots
            try (Statement st = conn.createStatement()) {
                ResultSet rs1 = st.executeQuery("SELECT count(*) FROM students WHERE email='smoke_student_2f43@example.com'");
                rs1.next();
                System.out.println("Smoke Student Count: " + rs1.getInt(1));

                ResultSet rs2 = st.executeQuery("SELECT count(*) FROM quiz_sessions");
                rs2.next();
                System.out.println("Quiz Sessions Count: " + rs2.getInt(1));

                ResultSet rs3 = st.executeQuery("SELECT count(*) FROM answers");
                rs3.next();
                System.out.println("Answers Count: " + rs3.getInt(1));

                ResultSet rs4 = st.executeQuery("SELECT count(*) FROM feature_snapshots");
                rs4.next();
                System.out.println("Feature Snapshots Count: " + rs4.getInt(1));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
