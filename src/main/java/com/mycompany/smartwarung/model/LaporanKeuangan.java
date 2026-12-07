package com.mycompany.smartwarung.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Menyimpan seluruh transaksi dan menghitung ringkasan keuangan warung.
 */
public class LaporanKeuangan {

    /** Insight saat pemasukan lebih besar daripada pengeluaran. */
    public static final String INSIGHT_SURPLUS =
            "Keuangan usaha menunjukkan saldo positif. Pertahankan pengelolaan pengeluaran dan pantau perkembangan pemasukan.";

    /** Insight saat pengeluaran lebih besar daripada pemasukan. */
    public static final String INSIGHT_DEFISIT =
            "Perhatian! Pengeluaran lebih besar daripada pemasukan. Evaluasi biaya operasional dan pengeluaran usaha.";

    /** Insight saat pemasukan dan pengeluaran sama besar. */
    public static final String INSIGHT_SEIMBANG =
            "Pemasukan dan pengeluaran berada pada jumlah yang sama. Tingkatkan pemasukan atau lakukan efisiensi pengeluaran.";

    private final List<Transaksi> daftar = new ArrayList<>();

    /**
     * Membuat laporan kosong.
     */
    public LaporanKeuangan() {
    }

    /**
     * Membuat laporan dari daftar transaksi yang sudah ada.
     *
     * @param transaksiAwal transaksi awal, misalnya hasil muat dari file
     * @throws IllegalArgumentException jika daftar null
     */
    public LaporanKeuangan(List<Transaksi> transaksiAwal) {
        if (transaksiAwal == null) {
            throw new IllegalArgumentException("Daftar transaksi tidak boleh null.");
        }
        daftar.addAll(transaksiAwal);
    }

    /**
     * Menambah satu transaksi.
     *
     * @param transaksi transaksi yang ditambahkan
     * @throws IllegalArgumentException jika transaksi null
     */
    public void tambah(Transaksi transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh null.");
        }
        daftar.add(transaksi);
    }

    /**
     * Menghapus satu transaksi.
     *
     * @param transaksi transaksi yang dihapus
     * @return {@code true} jika transaksi ditemukan dan dihapus
     */
    public boolean hapus(Transaksi transaksi) {
        return daftar.remove(transaksi);
    }

    /**
     * Mengambil seluruh transaksi.
     *
     * @return daftar transaksi yang tidak dapat diubah dari luar
     */
    public List<Transaksi> getDaftar() {
        return Collections.unmodifiableList(daftar);
    }

    /**
     * Menjumlahkan total transaksi berdasarkan arahnya.
     *
     * @param arus arah uang yang dijumlahkan
     * @return jumlah total dalam Rupiah
     */
    public long hitungTotal(Arus arus) {
        return daftar.stream()
                .filter(transaksi -> transaksi.getArus() == arus)
                .mapToLong(Transaksi::getTotal)
                .sum();
    }

    /**
     * Menghitung seluruh pemasukan (penjualan dan pemasukan lain).
     *
     * @return total pemasukan dalam Rupiah
     */
    public long getTotalPemasukan() {
        return hitungTotal(Arus.MASUK);
    }

    /**
     * Menghitung seluruh pengeluaran.
     *
     * @return total pengeluaran dalam Rupiah
     */
    public long getTotalPengeluaran() {
        return hitungTotal(Arus.KELUAR);
    }

    /**
     * Menghitung saldo: total pemasukan dikurangi total pengeluaran.
     *
     * @return saldo dalam Rupiah, bisa negatif
     */
    public long getSaldo() {
        return getTotalPemasukan() - getTotalPengeluaran();
    }

    /**
     * Menentukan pesan Smart Financial Insight berdasarkan saldo.
     *
     * @return salah satu dari {@link #INSIGHT_SURPLUS}, {@link #INSIGHT_DEFISIT}, atau {@link #INSIGHT_SEIMBANG}
     */
    public String getInsight() {
        long saldo = getSaldo();
        if (saldo > 0) {
            return INSIGHT_SURPLUS;
        }
        if (saldo < 0) {
            return INSIGHT_DEFISIT;
        }
        return INSIGHT_SEIMBANG;
    }
}
