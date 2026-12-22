package com.siplab.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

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

    /** Input wajib berupa bilangan bulat (boleh negatif; aturan nilai ditentukan setter model). */
    public static int bilanganBulat(String nilai, String label) {
        String v = wajibIsi(nilai, label);
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa bilangan bulat");
        }
    }

    /** Panjang input tidak boleh melebihi batas kolom database. */
    public static String maksPanjang(String nilai, String label, int max) {
        if (nilai.length() > max) {
            throw new IllegalArgumentException(label + " maksimal " + max + " karakter");
        }
        return nilai;
    }

    /** Tanggal wajib berformat yyyy-MM-dd, contoh 2026-12-22. */
    public static LocalDate tanggal(String nilai, String label) {
        String v = wajibIsi(nilai, label);
        try {
            return LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + " harus berformat yyyy-MM-dd, contoh 2026-12-22");
        }
    }
}
