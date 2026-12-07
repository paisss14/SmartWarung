package com.mycompany.smartwarung.model;

import java.time.LocalDate;

/**
 * Pemasukan dari penjualan barang.
 */
public class Penjualan extends TransaksiBarang {

    private static final long serialVersionUID = 3L;

    /**
     * Membuat transaksi penjualan.
     *
     * @param tanggal tanggal penjualan
     * @param namaBarang nama barang yang dijual
     * @param detail rincian jumlah, satuan, dan harga jual
     * @throws IllegalArgumentException jika ada data yang tidak valid
     */
    public Penjualan(LocalDate tanggal, String namaBarang, DetailBarang detail) {
        super(tanggal, namaBarang, detail);
    }

    @Override
    public String getJenis() {
        return "Penjualan";
    }

    @Override
    public Arus getArus() {
        return Arus.MASUK;
    }
}
