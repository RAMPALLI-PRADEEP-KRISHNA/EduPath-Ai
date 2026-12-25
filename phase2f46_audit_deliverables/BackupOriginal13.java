import java.sql.*;
import java.io.FileWriter;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;

public class BackupOriginal13 {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:mysql://127.0.0.1:3306/edupath_ai?useSSL=false&allowPublicKeyRetrieval=true";
        String user = "root";
        String pass = "groot";

        String[] targetCodes = {
            "UNI-PER-01", "UNI-PER-02", "UNI-PER-03", "UNI-PER-04",
            "UNI-PER-05", "UNI-PER-06", "UNI-PER-07", "UNI-PER-08",
            "UNI-PER-09", "UNI-PER-10", "UNI-PER-11", "UNI-PER-12",
            "UNI-MR-01"
        };

        Map<String, Object> backupData = new LinkedHashMap<>();

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            System.out.println("Connected to MySQL edupath_ai.");

            String sql = "SELECT id, question_id_code, category, options_json, updated_at FROM questions WHERE question_id_code = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (String code : targetCodes) {
                    ps.setString(1, code);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            Map<String, Object> row = new LinkedHashMap<>();
                            row.put("id", rs.getLong("id"));
                            row.put("questionIdCode", rs.getString("question_id_code"));
                            row.put("category", rs.getString("category"));
                            row.put("optionsJson", rs.getString("options_json"));
                            row.put("updatedAt", rs.getString("updated_at"));
                            backupData.put(code, row);
                            System.out.println("Backed up " + code + " (ID: " + rs.getLong("id") + ")");
                        } else {
                            System.err.println("WARNING: Target question not found: " + code);
                        }
                    }
                }
            }
        }

        ObjectMapper mapper = new ObjectMapper();
        String jsonOutput = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(backupData);
        try (FileWriter fw = new FileWriter("C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/backup_original_13_questions.json")) {
            fw.write(jsonOutput);
        }
        System.out.println("Backup written to backup_original_13_questions.json successfully. Total: " + backupData.size());
    }
}
