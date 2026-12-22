import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Konfigurasi koneksi database MySQL untuk aplikasi Perpustakaan.
 */
public class DatabaseConfig {
    public static final String URL =
            "jdbc:mysql://localhost:3306/Perpustakaan?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    public static final String USER = "root";
    public static final String PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL JDBC Driver tidak ditemukan: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
