package com.siplab.dao;

import com.siplab.model.Petugas;
import com.siplab.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Akses tabel petugas (dipakai untuk login). */
public class PetugasDao {
    /** Mengembalikan petugas bila username dan password cocok, atau null bila tidak. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, nama FROM petugas WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(rs.getInt("id"), rs.getString("username"), null, rs.getString("nama"));
                }
                return null;
            }
        }
    }
}
