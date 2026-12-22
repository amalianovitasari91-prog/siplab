package com.siplab.dao;

import com.siplab.model.Anggota;
import com.siplab.model.Dosen;
import com.siplab.model.Mahasiswa;
import com.siplab.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel anggota. Semua query memakai PreparedStatement dan try-with-resources. */
public class AnggotaDao implements Dao<Anggota> {
    private static final String KOLOM = "id, nama, no_hp, jenis, nim, prodi, nidn, unit";

    @Override
    public void simpan(Anggota a) throws SQLException {
        String sql = "INSERT INTO anggota (nama, no_hp, jenis, nim, prodi, nidn, unit) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, a);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Anggota a) throws SQLException {
        String sql = "UPDATE anggota SET nama=?, no_hp=?, jenis=?, nim=?, prodi=?, nidn=?, unit=? WHERE id=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, a);
            ps.setInt(8, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Anggota a) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM anggota WHERE id=?")) {
            ps.setInt(1, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM anggota ORDER BY nama";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return bacaDaftar(rs);
        }
    }

    /** Overloading 1: cari berdasarkan nama, NIM, atau NIDN. */
    public List<Anggota> cari(String kata) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM anggota "
                + "WHERE nama LIKE ? OR nim LIKE ? OR nidn LIKE ? ORDER BY nama";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + kata + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                return bacaDaftar(rs);
            }
        }
    }

    /** Overloading 2: cari dengan tambahan filter jenis (MAHASISWA / DOSEN). */
    public List<Anggota> cari(String kata, String jenis) throws SQLException {
        if (jenis == null || jenis.isEmpty() || "SEMUA".equals(jenis)) {
            return cari(kata);
        }
        String sql = "SELECT " + KOLOM + " FROM anggota "
                + "WHERE (nama LIKE ? OR nim LIKE ? OR nidn LIKE ?) AND jenis = ? ORDER BY nama";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + kata + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            ps.setString(4, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                return bacaDaftar(rs);
            }
        }
    }

    /** Cek kode duplikat: apakah NIM/NIDN anggota ini sudah dipakai anggota lain. */
    public boolean kodeSudahAda(Anggota a) throws SQLException {
        String sql = "SELECT COUNT(*) FROM anggota WHERE (nim = ? OR nidn = ?) AND id <> ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNomorInduk());
            ps.setString(2, a.getNomorInduk());
            ps.setInt(3, a.getId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // ---- pemetaan objek <-> baris tabel ----

    /** Parameter 1..7 pada INSERT dan UPDATE. NIM/prodi hanya untuk mahasiswa, NIDN/unit untuk dosen. */
    private void isiParameter(PreparedStatement ps, Anggota a) throws SQLException {
        boolean mahasiswa = "MAHASISWA".equals(a.getJenis());
        ps.setString(1, a.getNama());
        ps.setString(2, a.getNoHp());
        ps.setString(3, a.getJenis());
        setNullable(ps, 4, mahasiswa ? a.getNomorInduk() : null);
        setNullable(ps, 5, mahasiswa ? a.getUnitAsal() : null);
        setNullable(ps, 6, mahasiswa ? null : a.getNomorInduk());
        setNullable(ps, 7, mahasiswa ? null : a.getUnitAsal());
    }

    private void setNullable(PreparedStatement ps, int idx, String nilai) throws SQLException {
        if (nilai == null) {
            ps.setNull(idx, Types.VARCHAR);
        } else {
            ps.setString(idx, nilai);
        }
    }

    private List<Anggota> bacaDaftar(ResultSet rs) throws SQLException {
        List<Anggota> hasil = new ArrayList<>();
        while (rs.next()) {
            hasil.add(petakan(rs));
        }
        return hasil;
    }

    /** Kolom 'jenis' menentukan subclass yang dibuat (disimpan sebagai tipe Anggota = upcasting). Dipakai ulang oleh PeminjamanDao. */
    static Anggota petakan(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        if ("DOSEN".equals(rs.getString("jenis"))) {
            return new Dosen(id, nama, noHp, rs.getString("nidn"), rs.getString("unit"));
        }
        return new Mahasiswa(id, nama, noHp, rs.getString("nim"), rs.getString("prodi"));
    }
}
