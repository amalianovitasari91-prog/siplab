package com.siplab.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Pemformat tampilan angka. */
public final class Format {
    private static final DecimalFormat RUPIAH =
            new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("id-ID")));

    private Format() {
    }

    /** 18000 menjadi "Rp18.000". */
    public static String rupiah(int nilai) {
        return "Rp" + RUPIAH.format(nilai);
    }
}
