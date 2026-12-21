package com.siplab.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Satu-satunya class yang membuat koneksi ke MySQL (D2).
 * Konfigurasi dibaca dari db.properties di classpath (src/main/resources).
 */
public final class Koneksi {
    private Koneksi() {
    }

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new SQLException("File db.properties tidak ditemukan. "
                        + "Salin db.properties.example menjadi db.properties di src/main/resources.");
            }
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("Gagal membaca db.properties: " + e.getMessage(), e);
        }
        return DriverManager.getConnection(
                p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password", ""));
    }

    /** Pesan ramah untuk ditampilkan ke pengguna saat koneksi/query gagal. */
    public static String pesanRamah(SQLException e) {
        return "Tidak dapat mengakses database MySQL.\n"
                + "Pastikan MySQL berjalan, database 'siplab' sudah dibuat dari database/siplab.sql, "
                + "dan db.properties benar.\n\nDetail: " + e.getMessage();
    }
}
