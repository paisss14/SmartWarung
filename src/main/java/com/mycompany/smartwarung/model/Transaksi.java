package com.mycompany.smartwarung.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/**
 * Superclass dari semua transaksi keuangan warung.
 * Objek bersifat immutable: nilainya divalidasi sekali saat dibuat.
 */
public abstract class Transaksi implements Serializable {

    private static final long serialVersionUID = 3L;
    private static final String TANDA_KOSONG = "-";

    /** Format tanggal yang dipakai aplikasi: dd-MM-yyyy (ketat, 31-02 ditolak). */
    public static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final LocalDate tanggal;
    private final String keterangan;

    /**
     * Membuat transaksi.
     *
     * @param tanggal tanggal transaksi
     * @param keterangan nama barang atau keterangan transaksi
     * @throws IllegalArgumentException jika tanggal null atau keterangan kosong
     */
    protected Transaksi(LocalDate tanggal, String keterangan) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong.");
        }
        if (keterangan == null || keterangan.isBlank()) {
            throw new IllegalArgumentException("Keterangan tidak boleh kosong.");
        }
        this.tanggal = tanggal;
        this.keterangan = keterangan.trim();
    }

    /**
     * Mengambil tanggal transaksi.
     *
     * @return tanggal transaksi
     */
    public LocalDate getTanggal() {
        return tanggal;
    }

    /**
     * Mengambil tanggal dalam format dd-MM-yyyy.
     *
     * @return tanggal sebagai teks
     */
    public String getTanggalTeks() {
        return tanggal.format(FORMAT_TANGGAL);
    }

    /**
     * Mengambil nama barang atau keterangan transaksi.
     *
     * @return keterangan yang sudah dipangkas spasi di tepinya
     */
    public String getKeterangan() {
        return keterangan;
    }

    /**
     * Menghitung nilai uang transaksi.
     *
     * @return total dalam Rupiah
     */
    public abstract long getTotal();

    /**
     * Mengambil nama jenis transaksi untuk ditampilkan.
     *
     * @return nama jenis transaksi
     */
    public abstract String getJenis();

    /**
     * Menentukan apakah transaksi menambah atau mengurangi saldo.
     *
     * @return {@link Arus#MASUK} atau {@link Arus#KELUAR}
     */
    public abstract Arus getArus();

    /**
     * Mengambil teks jumlah barang, contoh {@code "10 pcs"}.
     *
     * @return teks jumlah, atau tanda "-" jika transaksi tidak memiliki jumlah
     */
    public String getRincianJumlah() {
        return TANDA_KOSONG;
    }

    /**
     * Mengambil teks harga per satuan, contoh {@code "Rp 2.000/pcs"}.
     *
     * @return teks harga, atau tanda "-" jika transaksi tidak memiliki harga satuan
     */
    public String getRincianHarga() {
        return TANDA_KOSONG;
    }
}
