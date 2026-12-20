package com.siplab.model;

import java.time.LocalDate;

/**
 * Satu baris alat di dalam transaksi peminjaman.
 * Hubungan composition: detail tidak berdiri sendiri di luar Peminjaman.
 */
public class DetailPeminjaman {
    private Alat alat;
    private int jumlah;
    private LocalDate tglKembali;   // null selama belum dikembalikan
    private int denda;

    public DetailPeminjaman() {
    }

    public DetailPeminjaman(Alat alat, int jumlah) {
        setAlat(alat);
        setJumlah(jumlah);
    }

    public Alat getAlat() {
        return alat;
    }

    public void setAlat(Alat alat) {
        if (alat == null) {
            throw new IllegalArgumentException("Alat tidak boleh kosong");
        }
        this.alat = alat;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }

    public int getDenda() {
        return denda;
    }

    public void setDenda(int denda) {
        this.denda = denda;
    }

    /**
     * Tandai alat sudah kembali dan hitung dendanya.
     * Pemanggilan alat.hitungDenda() bersifat polimorfis: Alat bisa
     * AlatElektronik atau AlatNonElektronik, tanpa instanceof / if jenis.
     */
    public void kembalikan(LocalDate tglKembali, int hariTerlambat) {
        this.tglKembali = tglKembali;
        this.denda = alat.hitungDenda(hariTerlambat, jumlah);
    }
}
