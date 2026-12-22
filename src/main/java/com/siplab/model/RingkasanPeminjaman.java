package com.siplab.model;

import java.time.LocalDate;

/** Ringkasan satu baris transaksi untuk tabel daftar (hasil JOIN dan agregasi), bukan entitas penuh. */
public class RingkasanPeminjaman {
    private final String no;
    private final LocalDate tanggal;
    private final String namaAnggota;
    private final String status;
    private final int totalAlat;
    private final int totalDenda;

    public RingkasanPeminjaman(String no, LocalDate tanggal, String namaAnggota,
                               String status, int totalAlat, int totalDenda) {
        this.no = no;
        this.tanggal = tanggal;
        this.namaAnggota = namaAnggota;
        this.status = status;
        this.totalAlat = totalAlat;
        this.totalDenda = totalDenda;
    }

    public String getNo() { return no; }
    public LocalDate getTanggal() { return tanggal; }
    public String getNamaAnggota() { return namaAnggota; }
    public String getStatus() { return status; }
    public int getTotalAlat() { return totalAlat; }
    public int getTotalDenda() { return totalDenda; }
}
