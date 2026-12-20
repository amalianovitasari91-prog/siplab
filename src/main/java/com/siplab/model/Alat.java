package com.siplab.model;

/**
 * Superclass abstract untuk objek yang dipinjam (F3 - inheritance).
 * Denda dihitung oleh subclass lewat overriding hitungDenda() (F4 - polymorphism).
 */
public abstract class Alat {
    private String kode;
    private String nama;
    private int stok;

    public Alat() {
    }

    public Alat(String kode, String nama, int stok) {
        setKode(kode);
        setNama(nama);
        setStok(stok);
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode alat tidak boleh kosong");
        }
        this.kode = kode.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama alat tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    /**
     * Denda keterlambatan.
     * @param hari   jumlah hari terlambat
     * @param jumlah jumlah unit yang dipinjam
     */
    public abstract int hitungDenda(int hari, int jumlah);

    /** Nilai kolom 'jenis' di tabel alat. */
    public abstract String getJenis();

    @Override
    public String toString() {
        return kode + " - " + nama + " (stok " + stok + ")";
    }
}
