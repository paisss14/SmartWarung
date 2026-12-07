package com.mycompany.smartwarung.model;

import java.time.LocalDate;

/**
 * Pemasukan di luar penjualan barang, misalnya tambahan modal, bonus, atau titip jual.
 * Hanya memiliki keterangan dan nominal, tanpa jumlah dan satuan.
 */
public class PemasukanLain extends Transaksi {

    private static final long serialVersionUID = 3L;

    /** Batas nominal pemasukan lain (Rupiah). */
    public static final long MAKS_NOMINAL = 1_000_000_000_000L;

    private final long nominal;

    /**
     * Membuat pemasukan lain.
     *
     * @param tanggal tanggal pemasukan
     * @param keterangan asal atau alasan pemasukan
     * @param nominal jumlah uang, lebih dari 0 dan paling banyak {@link #MAKS_NOMINAL}
     * @throws IllegalArgumentException jika ada data yang tidak valid
     */
    public PemasukanLain(LocalDate tanggal, String keterangan, long nominal) {
        super(tanggal, keterangan);
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal harus lebih dari 0.");
        }
        if (nominal > MAKS_NOMINAL) {
            throw new IllegalArgumentException("Nominal terlalu besar (maksimal 1000000000000).");
        }
        this.nominal = nominal;
    }

    @Override
    public long getTotal() {
        return nominal;
    }

    @Override
    public String getJenis() {
        return "Pemasukan Lain";
    }

    @Override
    public Arus getArus() {
        return Arus.MASUK;
    }
}
