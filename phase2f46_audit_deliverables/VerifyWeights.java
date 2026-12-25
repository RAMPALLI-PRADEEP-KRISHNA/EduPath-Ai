import java.sql.*;

public class VerifyWeights {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:mysql://127.0.0.1:3306/edupath_ai?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
        try (Connection c = DriverManager.getConnection(url, "root", "groot");
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                 "SELECT cp.course_id, c.name, cp.version, cp.status, cp.source, " +
                 "LENGTH(cp.interest_weights_json) as iw_len, " +
                 "LENGTH(cp.aptitude_weights_json) as aw_len, " +
                 "LENGTH(cp.riasec_weights_json) as rw_len, " +
                 "LENGTH(cp.study_weights_json) as sw_len, " +
                 "LENGTH(cp.situational_weights_json) as sit_len " +
                 "FROM course_profiles cp JOIN courses c ON cp.course_id = c.id " +
                 "ORDER BY cp.course_id")) {
            System.out.printf("%-10s | %-24s | %-7s | %-8s | %-16s | %-6s | %-6s | %-6s | %-6s | %-6s%n",
                "Course ID", "Name", "Version", "Status", "Source", "IW", "AW", "RW", "SW", "SitW");
            System.out.println("---------------------------------------------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-10d | %-24s | %-7s | %-8s | %-16s | %-6d | %-6d | %-6d | %-6d | %-6d%n",
                    rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                    rs.getInt(6), rs.getInt(7), rs.getInt(8), rs.getInt(9), rs.getInt(10));
            }
        }
    }
}
