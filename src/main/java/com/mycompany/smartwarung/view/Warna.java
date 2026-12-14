package com.mycompany.smartwarung.view;

/**
 * Kumpulan warna dan gaya CSS inline yang dipakai bersama oleh seluruh halaman.
 */
public final class Warna {

    /** Hijau untuk uang masuk. */
    public static final String MASUK = "#1e8449";
    /** Hijau muda untuk latar kartu uang masuk. */
    public static final String MASUK_MUDA = "#eafaf1";
    /** Merah untuk uang keluar. */
    public static final String KELUAR = "#c0392b";
    /** Merah muda untuk latar kartu uang keluar. */
    public static final String KELUAR_MUDA = "#fdedec";
    /** Biru untuk saldo. */
    public static final String SALDO = "#2874a6";
    /** Biru muda untuk latar kartu saldo. */
    public static final String SALDO_MUDA = "#eaf2f8";
    /** Ungu untuk pemasukan lain. */
    public static final String LAIN = "#7d3c98";
    /** Ungu muda untuk latar kartu pemasukan lain. */
    public static final String LAIN_MUDA = "#f4ecf7";
    /** Oranye untuk peringatan atau kondisi netral. */
    public static final String PERINGATAN = "#b9770e";
    /** Oranye muda untuk latar peringatan. */
    public static final String PERINGATAN_MUDA = "#fef5e7";
    /** Warna teks judul. */
    public static final String TEKS_JUDUL = "#1b2631";
    /** Warna teks keterangan. */
    public static final String TEKS_REDUP = "#566573";
    /** Warna latar halaman. */
    public static final String LATAR_HALAMAN = "#f4f6f7";
    /** Warna latar sidebar. */
    public static final String LATAR_SIDEBAR = "#1f3a4d";

    private static final String GAYA_JUDUL_HALAMAN =
            "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TEKS_JUDUL + ";";
    private static final String GAYA_JUDUL_KARTU =
            "-fx-font-size: 12px; -fx-text-fill: " + TEKS_REDUP + ";";

    private Warna() {
    }

    /**
     * Gaya untuk judul besar di bagian atas halaman.
     *
     * @return teks gaya CSS
     */
    public static String gayaJudulHalaman() {
        return GAYA_JUDUL_HALAMAN;
    }

    /**
     * Gaya untuk teks judul kecil di dalam kartu.
     *
     * @return teks gaya CSS
     */
    public static String gayaJudulKartu() {
        return GAYA_JUDUL_KARTU;
    }

    /**
     * Gaya untuk angka besar di dalam kartu.
     *
     * @param warna warna teks angka
     * @return teks gaya CSS
     */
    public static String gayaAngka(String warna) {
        return "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + warna + ";";
    }

    /**
     * Gaya kartu berlatar muda dengan garis tebal berwarna di sisi kiri.
     *
     * @param warna warna garis kiri
     * @param warnaMuda warna latar kartu
     * @return teks gaya CSS
     */
    public static String gayaKartu(String warna, String warnaMuda) {
        return "-fx-background-color: " + warnaMuda + "; -fx-background-radius: 10;"
                + " -fx-border-color: " + warna + "; -fx-border-radius: 10; -fx-border-width: 0 0 0 5;";
    }

    /**
     * Gaya kotak pesan berlatar muda dengan teks berwarna.
     *
     * @param warna warna teks
     * @param warnaMuda warna latar
     * @return teks gaya CSS
     */
    public static String gayaPesan(String warna, String warnaMuda) {
        return "-fx-background-color: " + warnaMuda + "; -fx-text-fill: " + warna + ";"
                + " -fx-font-size: 13px; -fx-padding: 10 14 10 14; -fx-background-radius: 8;";
    }
}