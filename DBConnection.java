import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Central place to obtain JDBC connections. Override credentials with env vars DB_USER / DB_PASSWORD. */
public class DBConnection {
    private static final String URL =
        "jdbc:mysql://localhost:3306/sports_club?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "root");

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
