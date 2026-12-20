package com.siplab.model;

/** Alat non-elektronik: denda Rp2.000 per unit per hari terlambat. */
public class AlatNonElektronik extends Alat {
    public static final int TARIF_DENDA = 2000;

    public AlatNonElektronik() {
        super();
    }

    public AlatNonElektronik(String kode, String nama, int stok) {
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
        return "NONELEKTRONIK";
    }
}
