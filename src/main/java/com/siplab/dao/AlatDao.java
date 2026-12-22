package com.siplab.dao;

import com.siplab.model.Alat;
import com.siplab.model.AlatElektronik;
import com.siplab.model.AlatNonElektronik;
import com.siplab.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel alat (DAO kedua yang mengimplementasikan Dao<T>). Semua query memakai PreparedStatement. */
public class AlatDao implements Dao<Alat> {
    private static final String KOLOM = "kode, nama, stok, jenis";

    @Override
    public void simpan(Alat a) throws SQLException {
        String sql = "INSERT INTO alat (kode, nama, stok, jenis) VALUES (?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getKode());
            ps.setString(2, a.getNama());
            ps.setInt(3, a.getStok());
            ps.setString(4, a.getJenis());
            ps.executeUpdate();
        }
    }

    /** Mengubah nama, stok, dan jenis. Kode (primary key) tidak diubah. */
    @Override
    public void ubah(Alat a) throws SQLException {
        String sql = "UPDATE alat SET nama=?, stok=?, jenis=? WHERE kode=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNama());
            ps.setInt(2, a.getStok());
            ps.setString(3, a.getJenis());
            ps.setString(4, a.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Alat a) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM alat WHERE kode=?")) {
            ps.setString(1, a.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Alat> cariSemua() throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM alat ORDER BY kode";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return bacaDaftar(rs);
        }
    }

    /** Overloading 1: cari berdasarkan kode atau nama. */
    public List<Alat> cari(String kata) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM alat WHERE kode LIKE ? OR nama LIKE ? ORDER BY kode";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + kata + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                return bacaDaftar(rs);
            }
        }
    }

    /** Overloading 2: cari dengan tambahan filter jenis (ELEKTRONIK / NONELEKTRONIK). */
    public List<Alat> cari(String kata, String jenis) throws SQLException {
        if (jenis == null || jenis.isEmpty() || "SEMUA".equals(jenis)) {
            return cari(kata);
        }
        String sql = "SELECT " + KOLOM + " FROM alat WHERE (kode LIKE ? OR nama LIKE ?) AND jenis = ? ORDER BY kode";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + kata + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                return bacaDaftar(rs);
            }
        }
    }

    /** Cek kode duplikat sebelum insert. */
    public boolean kodeSudahAda(String kode) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM alat WHERE kode = ?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private List<Alat> bacaDaftar(ResultSet rs) throws SQLException {
        List<Alat> hasil = new ArrayList<>();
        while (rs.next()) {
            hasil.add(petakan(rs));
        }
        return hasil;
    }

    /** Kolom 'jenis' menentukan subclass yang dibuat (disimpan sebagai tipe Alat = upcasting). Dipakai ulang oleh PeminjamanDao. */
    static Alat petakan(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        int stok = rs.getInt("stok");
        if ("ELEKTRONIK".equals(rs.getString("jenis"))) {
            return new AlatElektronik(kode, nama, stok);
        }
        return new AlatNonElektronik(kode, nama, stok);
    }

    /**
     * Mengurangi stok. Memakai Connection milik pemanggil agar ikut dalam satu transaksi JDBC.
     * Syarat "stok >= jumlah" ada di query supaya pengecekan dan pengurangan terjadi atomik.
     */
    public void kurangiStok(Connection c, String kode, int jumlah) throws SQLException {
        String sql = "UPDATE alat SET stok = stok - ? WHERE kode = ? AND stok >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setString(2, kode);
            ps.setInt(3, jumlah);
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Stok alat " + kode + " tidak cukup");
            }
        }
    }

    /** Menambah stok (saat alat dikembalikan). Ikut transaksi milik pemanggil. */
    public void tambahStok(Connection c, String kode, int jumlah) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE alat SET stok = stok + ? WHERE kode = ?")) {
            ps.setInt(1, jumlah);
            ps.setString(2, kode);
            ps.executeUpdate();
        }
    }
}
