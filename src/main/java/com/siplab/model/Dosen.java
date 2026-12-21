package com.siplab.model;

/** Anggota berjenis dosen: batas 5 alat, lama pinjam 7 hari. */
public class Dosen extends Anggota {
    private String nidn;
    private String unit;

    public Dosen() {
        super();
    }

    public Dosen(int id, String nama, String noHp, String nidn, String unit) {
        super(id, nama, noHp);
        setNidn(nidn);
        this.unit = unit;
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        if (nidn == null || nidn.trim().isEmpty()) {
            throw new IllegalArgumentException("NIDN tidak boleh kosong");
        }
        this.nidn = nidn.trim();
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    @Override
    public int getBatasPinjam() {
        return 5;
    }

    @Override
    public int getLamaPinjam() {
        return 7;
    }

    @Override
    public String getJenis() {
        return "DOSEN";
    }

    @Override
    public String getNomorInduk() {
        return nidn;
    }

    @Override
    public String getUnitAsal() {
        return unit;
    }
}
