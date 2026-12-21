package com.siplab.model;

/** Anggota berjenis mahasiswa: batas 2 alat, lama pinjam 3 hari. */
public class Mahasiswa extends Anggota {
    private String nim;
    private String prodi;

    public Mahasiswa() {
        super();
    }

    public Mahasiswa(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp);      // memanggil constructor superclass
        setNim(nim);
        this.prodi = prodi;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        if (nim == null || nim.trim().isEmpty()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong");
        }
        this.nim = nim.trim();
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        this.prodi = prodi;
    }

    @Override
    public int getBatasPinjam() {
        return 2;
    }

    @Override
    public int getLamaPinjam() {
        return 3;
    }

    @Override
    public String getJenis() {
        return "MAHASISWA";
    }

    @Override
    public String getNomorInduk() {
        return nim;
    }

    @Override
    public String getUnitAsal() {
        return prodi;
    }
}
