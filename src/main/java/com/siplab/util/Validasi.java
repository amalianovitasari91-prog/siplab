package com.siplab.util;

/** Validasi input form. Semua method melempar IllegalArgumentException berisi pesan ramah. */
public final class Validasi {
    private Validasi() {
    }

    /** Input wajib diisi. Mengembalikan nilai yang sudah di-trim. */
    public static String wajibIsi(String nilai, String label) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " tidak boleh kosong");
        }
        return nilai.trim();
    }

    /** Input wajib berupa angka saja dengan panjang min..max digit. */
    public static String harusAngka(String nilai, String label, int min, int max) {
        String v = wajibIsi(nilai, label);
        if (!v.matches("\\d{" + min + "," + max + "}")) {
            throw new IllegalArgumentException(
                    label + " harus berupa angka " + min + "-" + max + " digit");
        }
        return v;
    }
}
