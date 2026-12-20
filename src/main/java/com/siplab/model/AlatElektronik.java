package com.siplab.model;

/** Alat elektronik: denda Rp5.000 per unit per hari terlambat. */
public class AlatElektronik extends Alat {
    public static final int TARIF_DENDA = 5000;

    public AlatElektronik() {
        super();
    }

    public AlatElektronik(String kode, String nama, int stok) {
        super(kode, nama, stok);
    }

    @Override
    public int hitungDenda(int hari, int jumlah) {
        if (hari <= 0) {
            return 0;
        }
        return hari * jumlah * TARIF_DENDA;
    }

    @Override
    public String getJenis() {
        return "ELEKTRONIK";
    }
}
