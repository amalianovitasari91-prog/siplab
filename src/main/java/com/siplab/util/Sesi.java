package com.siplab.util;

import com.siplab.model.Petugas;

/** Menyimpan petugas yang sedang login. */
public final class Sesi {
    private static Petugas petugasAktif;

    private Sesi() {
    }

    public static Petugas getPetugasAktif() {
        return petugasAktif;
    }

    public static void setPetugasAktif(Petugas petugas) {
        petugasAktif = petugas;
    }
}
