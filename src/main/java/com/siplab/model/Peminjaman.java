package com.siplab.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Header transaksi peminjaman.
 * - Aggregation ke Anggota (anggota ada tanpa peminjaman)
 * - Association ke Petugas
 * - Composition dengan DetailPeminjaman (detail ikut hidup-mati bersama header)
 */
public class Peminjaman {
    public static final String STATUS_DIPINJAM = "DIPINJAM";
    public static final String STATUS_KEMBALI = "KEMBALI";

    private String no;
    private LocalDate tanggal;
    private Anggota anggota;
    private Petugas petugas;
    private String status = STATUS_DIPINJAM;
    private final List<DetailPeminjaman> details = new ArrayList<>();

    public Peminjaman() {
    }

    public Peminjaman(String no, LocalDate tanggal, Anggota anggota, Petugas petugas) {
        setNo(no);
        setTanggal(tanggal);
        setAnggota(anggota);
        this.petugas = petugas;
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        if (no == null || no.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor peminjaman tidak boleh kosong");
        }
        this.no = no.trim();
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong");
        }
        this.tanggal = tanggal;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public void setAnggota(Anggota anggota) {
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota tidak boleh kosong");
        }
        this.anggota = anggota;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        this.petugas = petugas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<DetailPeminjaman> getDetails() {
        return details;
    }

    /** Overloading 1: tambah detail yang sudah jadi. */
    public void tambahDetail(DetailPeminjaman detail) {
        details.add(detail);
    }

    /** Overloading 2: tambah detail dari alat dan jumlah. */
    public void tambahDetail(Alat alat, int jumlah) {
        details.add(new DetailPeminjaman(alat, jumlah));
    }

    /** Total unit alat di seluruh detail (dipakai untuk cek batas pinjam di Hari 4). */
    public int getTotalJumlah() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getJumlah();
        }
        return total;
    }

    /** Tanggal jatuh tempo = tanggal pinjam + lama pinjam jenis anggota (polimorfis). */
    public LocalDate getJatuhTempo() {
        return tanggal.plusDays(anggota.getLamaPinjam());
    }

    /** Mengembalikan semua alat pada tanggal tertentu dan menghitung denda tiap detail. */
    public void kembalikanSemua(LocalDate tglKembali) {
        long selisih = ChronoUnit.DAYS.between(getJatuhTempo(), tglKembali);
        int hariTerlambat = (int) Math.max(0, selisih);
        for (DetailPeminjaman d : details) {
            d.kembalikan(tglKembali, hariTerlambat);
        }
        status = STATUS_KEMBALI;
    }

    /** Total denda: loop atas detail, tiap detail memanggil hitungDenda() milik alatnya. */
    public int getTotalDenda() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getDenda();
        }
        return total;
    }
}
