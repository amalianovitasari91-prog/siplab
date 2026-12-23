package com.siplab.dao;

import com.siplab.model.Alat;
import com.siplab.model.DetailPeminjaman;
import com.siplab.model.Peminjaman;
import com.siplab.model.Petugas;
import com.siplab.model.RekapAnggota;
import com.siplab.model.RingkasanPeminjaman;
import com.siplab.util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses tabel peminjaman dan detail_peminjaman.
 * Method yang menulis data menerima Connection dari PeminjamanService agar semuanya
 * berada dalam satu transaksi JDBC (commit/rollback diatur oleh service, bukan di sini).
 */
public class PeminjamanDao {

    /** Nomor berikutnya, misalnya PJM-0003 menjadi PJM-0004. Dipanggil di dalam transaksi. */
    public String nomorBerikutnya(Connection c) throws SQLException {
        String sql = "SELECT no FROM peminjaman ORDER BY no DESC LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int terakhir = 0;
            if (rs.next()) {
                terakhir = Integer.parseInt(rs.getString("no").substring(4));
            }
            return String.format("PJM-%04d", terakhir + 1);
        }
    }

    /** Menyimpan header lalu semua detail memakai Connection milik pemanggil. */
    public void simpan(Connection c, Peminjaman p) throws SQLException {
        String sqlHeader = "INSERT INTO peminjaman (no, tanggal, id_anggota, id_petugas, status) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sqlHeader)) {
            ps.setString(1, p.getNo());
            ps.setDate(2, Date.valueOf(p.getTanggal()));
            ps.setInt(3, p.getAnggota().getId());
            ps.setInt(4, p.getPetugas().getId());
            ps.setString(5, p.getStatus());
            ps.executeUpdate();
        }
        String sqlDetail = "INSERT INTO detail_peminjaman (no_peminjaman, kode_alat, jumlah, tgl_kembali, denda) "
                + "VALUES (?,?,?,NULL,0)";
        try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
            for (DetailPeminjaman d : p.getDetails()) {
                ps.setString(1, p.getNo());
                ps.setString(2, d.getAlat().getKode());
                ps.setInt(3, d.getJumlah());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Menyimpan tanggal kembali dan denda tiap detail, lalu mengubah status header. */
    public void tandaiKembali(Connection c, Peminjaman p) throws SQLException {
        String sqlDetail = "UPDATE detail_peminjaman SET tgl_kembali = ?, denda = ? "
                + "WHERE no_peminjaman = ? AND kode_alat = ?";
        try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
            for (DetailPeminjaman d : p.getDetails()) {
                ps.setDate(1, Date.valueOf(d.getTglKembali()));
                ps.setInt(2, d.getDenda());
                ps.setString(3, p.getNo());
                ps.setString(4, d.getAlat().getKode());
                ps.addBatch();
            }
            ps.executeBatch();
        }
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE peminjaman SET status = ? WHERE no = ? AND status = 'DIPINJAM'")) {
            ps.setString(1, p.getStatus());
            ps.setString(2, p.getNo());
            if (ps.executeUpdate() == 0) {
                // sudah dikembalikan dari jendela lain: service akan rollback, stok tidak dobel
                throw new SQLException("Transaksi " + p.getNo() + " sudah dikembalikan");
            }
        }
    }

    /** Daftar transaksi untuk tabel: JOIN anggota + LEFT JOIN detail dengan agregasi SUM. */
    public List<RingkasanPeminjaman> cariRingkasan() throws SQLException {
        String sql = "SELECT p.no, p.tanggal, a.nama, p.status, "
                + "COALESCE(SUM(d.jumlah), 0) AS total_alat, COALESCE(SUM(d.denda), 0) AS total_denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "LEFT JOIN detail_peminjaman d ON d.no_peminjaman = p.no "
                + "GROUP BY p.no, p.tanggal, a.nama, p.status "
                + "ORDER BY p.tanggal DESC, p.no DESC";
        List<RingkasanPeminjaman> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new RingkasanPeminjaman(rs.getString("no"), rs.getDate("tanggal").toLocalDate(),
                        rs.getString("nama"), rs.getString("status"),
                        rs.getInt("total_alat"), rs.getInt("total_denda")));
            }
        }
        return hasil;
    }

    /** L2: rekap per anggota pada rentang tanggal (JOIN 3 tabel + COUNT/SUM/GROUP BY). */
    public List<RekapAnggota> rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT a.nama, a.jenis, COUNT(DISTINCT p.no) AS jumlah_transaksi, "
                + "SUM(d.jumlah) AS total_alat, SUM(d.denda) AS total_denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY a.id, a.nama, a.jenis "
                + "ORDER BY jumlah_transaksi DESC, a.nama";
        List<RekapAnggota> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapAnggota(rs.getString("nama"), rs.getString("jenis"),
                            rs.getInt("jumlah_transaksi"), rs.getInt("total_alat"), rs.getInt("total_denda")));
                }
            }
        }
        return hasil;
    }

    /**
     * Mengambil satu transaksi lengkap: header, anggota (Mahasiswa/Dosen), petugas,
     * dan semua detail beserta objek alatnya (AlatElektronik/AlatNonElektronik).
     * Mengembalikan null bila nomor tidak ditemukan.
     */
    public Peminjaman cariByNo(String no) throws SQLException {
        String sqlHeader = "SELECT p.no, p.tanggal, p.status, pt.id AS pt_id, pt.username, pt.nama AS nama_petugas, a.* "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN petugas pt ON pt.id = p.id_petugas "
                + "WHERE p.no = ?";
        String sqlDetail = "SELECT d.jumlah, d.tgl_kembali, d.denda, al.kode, al.nama, al.stok, al.jenis "
                + "FROM detail_peminjaman d "
                + "JOIN alat al ON al.kode = d.kode_alat "
                + "WHERE d.no_peminjaman = ? ORDER BY d.id";
        try (Connection c = Koneksi.getConnection()) {
            Peminjaman p;
            try (PreparedStatement ps = c.prepareStatement(sqlHeader)) {
                ps.setString(1, no);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    Petugas petugas = new Petugas();
                    petugas.setId(rs.getInt("pt_id"));
                    petugas.setUsername(rs.getString("username"));
                    petugas.setNama(rs.getString("nama_petugas"));
                    p = new Peminjaman(rs.getString("no"), rs.getDate("tanggal").toLocalDate(),
                            AnggotaDao.petakan(rs), petugas);
                    p.setStatus(rs.getString("status"));
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
                ps.setString(1, no);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Alat alat = AlatDao.petakan(rs);
                        DetailPeminjaman d = new DetailPeminjaman(alat, rs.getInt("jumlah"));
                        Date kembali = rs.getDate("tgl_kembali");
                        d.setTglKembali(kembali == null ? null : kembali.toLocalDate());
                        d.setDenda(rs.getInt("denda"));
                        p.tambahDetail(d);
                    }
                }
            }
            return p;
        }
    }
}
