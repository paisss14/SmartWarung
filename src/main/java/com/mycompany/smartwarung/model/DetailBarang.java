package com.mycompany.smartwarung.model;

import java.io.Serializable;

/**
 * Rincian barang pada transaksi: jumlah, satuan, dan harga per satuan.
 * Contoh: 100 gram gula dengan harga Rp 15 per gram.
 */
public final class DetailBarang implements Serializable {

    private static final long serialVersionUID = 3L;

    /** Batas jumlah barang per transaksi. */
    public static final double MAKS_JUMLAH = 1_000_000.0;

    /** Batas harga per satuan (Rupiah). */
    public static final long MAKS_HARGA = 1_000_000_000L;

    private final double jumlah;
    private final String satuan;
    private final long hargaSatuan;

    /**
     * Membuat rincian barang.
     *
     * @param jumlah jumlah barang, lebih dari 0 dan paling banyak {@link #MAKS_JUMLAH}
     * @param satuan satuan barang, misalnya pcs, gram, atau kg
     * @param hargaSatuan harga per satuan, lebih dari 0 dan paling banyak {@link #MAKS_HARGA}
     * @throws IllegalArgumentException jika ada nilai yang tidak valid
     */
    public DetailBarang(double jumlah, String satuan, long hargaSatuan) {
        if (!Double.isFinite(jumlah) || jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        if (jumlah > MAKS_JUMLAH) {
            throw new IllegalArgumentException("Jumlah terlalu besar (maksimal 1000000).");
        }
        if (satuan == null || satuan.isBlank()) {
            throw new IllegalArgumentException("Satuan tidak boleh kosong.");
        }
        if (hargaSatuan <= 0) {
            throw new IllegalArgumentException("Harga per satuan harus lebih dari 0.");
        }
        if (hargaSatuan > MAKS_HARGA) {
            throw new IllegalArgumentException("Harga per satuan terlalu besar (maksimal 1000000000).");
        }
        this.jumlah = jumlah;
        this.satuan = satuan.trim();
        this.hargaSatuan = hargaSatuan;
    }

    /**
     * Mengambil jumlah barang.
     *
     * @return jumlah barang
     */
    public double getJumlah() {
        return jumlah;
    }

    /**
     * Mengambil satuan barang.
     *
     * @return satuan barang
     */
    public String getSatuan() {
        return satuan;
    }

    /**
     * Mengambil harga per satuan.
     *
     * @return harga per satuan dalam Rupiah
     */
    public long getHargaSatuan() {
        return hargaSatuan;
    }

    /**
     * Menghitung total harga: jumlah dikali harga per satuan, dibulatkan ke Rupiah terdekat.
     *
     * @return total harga dalam Rupiah
     */
    public long getTotal() {
        return Math.round(jumlah * hargaSatuan);
    }

    /**
     * Memformat jumlah beserta satuannya, contoh {@code "10 pcs"} atau {@code "0.5 kg"}.
     *
     * @return teks jumlah dan satuan
     */
    public String formatJumlah() {
        String angka = jumlah == Math.floor(jumlah) ? String.valueOf((long) jumlah) : String.valueOf(jumlah);
        return angka + " " + satuan;
    }

    /**
     * Memformat harga per satuan, contoh {@code "Rp 15.000/kg"}.
     *
     * @return teks harga per satuan
     */
    public String formatHarga() {
        return FormatRupiah.format(hargaSatuan) + "/" + satuan;
    }
}
