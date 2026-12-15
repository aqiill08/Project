package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class KoneksiDB {
    private static final String URL = "jdbc:mysql://localhost:3306/db_rafly_jaya_ban";
    private static final String USER = "root";
    private static final String PASS = ""; // Sesuaikan jika MySQL pakai password

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Gagal terhubung ke database: " + e.getMessage(), 
                "Error Koneksi", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}