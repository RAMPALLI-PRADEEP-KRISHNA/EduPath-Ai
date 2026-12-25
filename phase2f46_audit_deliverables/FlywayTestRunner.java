import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class FlywayTestRunner {
    public static void main(String[] args) {
        System.out.println("FlywayTestRunner initialized.");
        System.out.println("Flyway class: " + Flyway.class.getName());
    }
}
