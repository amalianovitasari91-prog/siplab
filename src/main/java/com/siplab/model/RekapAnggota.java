package com.siplab.model;

/** Satu baris laporan rekap per periode (hasil JOIN + agregasi). */
public class RekapAnggota {
    private final String nama;
    private final String jenis;
    private final int jumlahTransaksi;
    private final int totalAlat;
    private final int totalDenda;

    public RekapAnggota(String nama, String jenis, int jumlahTransaksi, int totalAlat, int totalDenda) {
        this.nama = nama;
        this.jenis = jenis;
        this.jumlahTransaksi = jumlahTransaksi;
        this.totalAlat = totalAlat;
        this.totalDenda = totalDenda;
    }

    public String getNama() { return nama; }
    public String getJenis() { return jenis; }
    public int getJumlahTransaksi() { return jumlahTransaksi; }
    public int getTotalAlat() { return totalAlat; }
    public int getTotalDenda() { return totalDenda; }
}
