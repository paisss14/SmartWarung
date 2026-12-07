package com.mycompany.smartwarung.model;

import java.util.Locale;

/**
 * Utilitas untuk menampilkan angka sebagai mata uang Rupiah.
 */
public final class FormatRupiah {

    private static final Locale LOCALE_INDONESIA = Locale.forLanguageTag("id-ID");

    private FormatRupiah() {
    }

    /**
     * Mengubah angka menjadi teks Rupiah, contoh {@code 15000} menjadi {@code "Rp 15.000"}.
     *
     * @param nominal angka yang akan diformat
     * @return teks Rupiah dengan pemisah ribuan titik
     */
    public static String format(long nominal) {
        return String.format(LOCALE_INDONESIA, "Rp %,d", nominal);
    }
}
