package service;

import config.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Kasir;
import model.Pemilik;
import model.Pengguna;

public class AuthService {

    public Pengguna login(String username, String password) {
        String sql = "SELECT * FROM pengguna WHERE username = ? AND password = ?";
        
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String id = rs.getString("id_pengguna");
                String nama = rs.getString("nama");
                String peran = rs.getString("peran");
                String shift = rs.getString("shift");

                // Mengembalikan subclass yang sesuai (Polymorphism)
                if (peran.equalsIgnoreCase("Pemilik")) {
                    return new Pemilik(id, nama, username, password);
                } else if (peran.equalsIgnoreCase("Kasir")) {
                    return new Kasir(id, nama, username, password, shift);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error Login: " + e.getMessage());
        }
        return null; // Login gagal
    }
}