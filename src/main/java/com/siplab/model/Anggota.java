package com.siplab.model;

/**
 * Superclass abstract untuk aktor peminjam (F3 - inheritance, F2 - encapsulation).
 * Aturan batas dan lama pinjam didefinisikan oleh subclass lewat overriding (F4).
 */
public abstract class Anggota {
    private int id;
    private String nama;
    private String noHp;

    /** Constructor kosong. */
    public Anggota() {
    }

    /** Constructor berparameter (data dari database, sudah punya id). */
    public Anggota(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);      // lewat setter agar divalidasi
        this.noHp = noHp;
    }

    /** Overloading constructor: data baru yang belum punya id. */
    public Anggota(String nama, String noHp) {
        this(0, nama, noHp);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    /** Batas jumlah alat yang boleh dipinjam dalam satu transaksi. */
    public abstract int getBatasPinjam();

    /** Lama pinjam dalam hari. */
    public abstract int getLamaPinjam();

    /** Nilai kolom 'jenis' di tabel anggota. */
    public abstract String getJenis();

    /** Nomor induk: NIM untuk mahasiswa, NIDN untuk dosen. */
    public abstract String getNomorInduk();

    /** Asal: prodi untuk mahasiswa, unit untuk dosen. */
    public abstract String getUnitAsal();

    @Override
    public String toString() {
        return getJenis() + " - " + nama;
    }
}
