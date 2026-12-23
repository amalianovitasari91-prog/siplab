package com.siplab.service;

import com.siplab.dao.AlatDao;
import com.siplab.dao.PeminjamanDao;
import com.siplab.model.Anggota;
import com.siplab.model.DetailPeminjaman;
import com.siplab.model.Peminjaman;
import com.siplab.model.Petugas;
import com.siplab.model.RekapAnggota;
import com.siplab.model.RingkasanPeminjaman;
import com.siplab.util.Koneksi;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Aturan bisnis dan batas transaksi (D4).
 * Service memegang Connection dan menentukan kapan commit atau rollback,
 * sedangkan DAO hanya menjalankan query.
 */
public class PeminjamanService {
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final AlatDao alatDao = new AlatDao();

    /**
     * Mencatat peminjaman: header + semua detail disimpan dan stok dikurangi dalam SATU transaksi.
     * Bila ada yang gagal (misalnya stok tidak cukup), semuanya dibatalkan (rollback).
     */
    public Peminjaman pinjam(Anggota anggota, Petugas petugas, LocalDate tanggal,
                             List<DetailPeminjaman> daftar) throws SQLException {
        periksaAturan(anggota, petugas, tanggal, daftar);

        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                Peminjaman p = new Peminjaman(peminjamanDao.nomorBerikutnya(c), tanggal, anggota, petugas);
                for (DetailPeminjaman d : daftar) {
                    p.tambahDetail(d);
                }
                peminjamanDao.simpan(c, p);
                for (DetailPeminjaman d : p.getDetails()) {
                    alatDao.kurangiStok(c, d.getAlat().getKode(), d.getJumlah());
                }
                c.commit();
                return p;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Menghitung denda pengembalian tanpa menyimpan apa pun (pratinjau). */
    public Peminjaman pratinjauPengembalian(String no, LocalDate tglKembali) throws SQLException {
        return ambilDanHitung(no, tglKembali);
    }

    /**
     * Mencatat pengembalian: denda tiap alat dihitung, status berubah, dan stok bertambah
     * dalam SATU transaksi JDBC.
     */
    public Peminjaman kembalikan(String no, LocalDate tglKembali) throws SQLException {
        Peminjaman p = ambilDanHitung(no, tglKembali);

        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                peminjamanDao.tandaiKembali(c, p);
                for (DetailPeminjaman d : p.getDetails()) {
                    alatDao.tambahStok(c, d.getAlat().getKode(), d.getJumlah());
                }
                c.commit();
                return p;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public Peminjaman cariByNo(String no) throws SQLException {
        return peminjamanDao.cariByNo(no);
    }

    public List<RingkasanPeminjaman> daftarTransaksi() throws SQLException {
        return peminjamanDao.cariRingkasan();
    }

    public List<RekapAnggota> rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        if (akhir.isBefore(awal)) {
            throw new IllegalArgumentException("Tanggal akhir tidak boleh sebelum tanggal awal");
        }
        return peminjamanDao.rekapPeriode(awal, akhir);
    }

    // ---------- aturan bisnis ----------

    /**
     * Batas pinjam diperiksa di sini. getBatasPinjam() bersifat polimorfis:
     * Mahasiswa 2 alat, Dosen 5 alat, tanpa if/instanceof jenis anggota.
     */
    private void periksaAturan(Anggota anggota, Petugas petugas, LocalDate tanggal, List<DetailPeminjaman> daftar) {
        if (anggota == null) {
            throw new IllegalArgumentException("Pilih anggota terlebih dahulu");
        }
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas belum login");
        }
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal pinjam tidak boleh kosong");
        }
        if (daftar == null || daftar.isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu alat");
        }
        Set<String> kodeSudahAda = new HashSet<>();
        int total = 0;
        for (DetailPeminjaman d : daftar) {
            if (!kodeSudahAda.add(d.getAlat().getKode())) {
                throw new IllegalArgumentException("Alat " + d.getAlat().getKode() + " muncul lebih dari satu kali");
            }
            total += d.getJumlah();
        }
        if (total > anggota.getBatasPinjam()) {
            throw new IllegalArgumentException("Batas pinjam " + anggota.getJenis() + " maksimal "
                    + anggota.getBatasPinjam() + " alat per transaksi (diminta " + total + ")");
        }
    }

    /**
     * Mengambil transaksi, memeriksa statusnya, lalu menghitung denda lewat model.
     * kembalikanSemua() memanggil alat.hitungDenda() pada tiap detail (polimorfis).
     */
    private Peminjaman ambilDanHitung(String no, LocalDate tglKembali) throws SQLException {
        if (no == null || no.trim().isEmpty()) {
            throw new IllegalArgumentException("Pilih transaksi terlebih dahulu");
        }
        if (tglKembali == null) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh kosong");
        }
        Peminjaman p = peminjamanDao.cariByNo(no);
        if (p == null) {
            throw new IllegalArgumentException("Transaksi " + no + " tidak ditemukan");
        }
        if (Peminjaman.STATUS_KEMBALI.equals(p.getStatus())) {
            throw new IllegalArgumentException("Transaksi " + no + " sudah dikembalikan");
        }
        if (tglKembali.isBefore(p.getTanggal())) {
            throw new IllegalArgumentException(
                    "Tanggal kembali tidak boleh sebelum tanggal pinjam (" + p.getTanggal() + ")");
        }
        p.kembalikanSemua(tglKembali);
        return p;
    }
}
