import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection.java
 * Manages JDBC connection to MySQL for the Blood Bank Management System.
 */
public class DBConnection {

    // ── Configure these to match your local MySQL setup ──────────────────────
    private static final String URL      = "jdbc:mysql://localhost:3306/blood_bank_db"
                                         + "?useSSL=false&serverTimezone=UTC";
    private static final String USER     = "root";   // change if needed
    private static final String PASSWORD = "";        // change if needed
    // ─────────────────────────────────────────────────────────────────────────

    private static Connection connection = null;

    /**
     * Returns a singleton Connection object.
     * Creates the connection on the first call.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Load the MySQL JDBC driver (required for older driver versions)
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connected to MySQL successfully.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found. "
                        + "Add mysql-connector-j.jar to the classpath.\n" + e.getMessage());
            }
        }
        return connection;
    }

    /**
     * Closes the connection if it is open.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[DB] Connection closed.");
            } catch (SQLException e) {
                System.err.println("[DB] Error closing connection: " + e.getMessage());
            }
        }
    }
}
