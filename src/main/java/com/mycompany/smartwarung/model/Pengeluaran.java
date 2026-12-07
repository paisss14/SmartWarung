package com.mycompany.smartwarung.model;

import java.time.LocalDate;

/**
 * Pengeluaran untuk membeli barang (stok atau kebutuhan warung).
 */
public class Pengeluaran extends TransaksiBarang {

    private static final long serialVersionUID = 3L;

    /**
     * Membuat transaksi pengeluaran.
     *
     * @param tanggal tanggal pembelian
     * @param namaBarang nama barang yang dibeli
     * @param detail rincian jumlah, satuan, dan harga beli
     * @throws IllegalArgumentException jika ada data yang tidak valid
     */
    public Pengeluaran(LocalDate tanggal, String namaBarang, DetailBarang detail) {
        super(tanggal, namaBarang, detail);
    }

    @Override
    public String getJenis() {
        return "Pengeluaran";
    }

    @Override
    public Arus getArus() {
        return Arus.KELUAR;
    }
}
