package com.mycompany.smartwarung.model;

import java.time.LocalDate;

/**
 * Transaksi yang melibatkan barang: punya jumlah, satuan, dan harga per satuan.
 */
public abstract class TransaksiBarang extends Transaksi {

    private static final long serialVersionUID = 3L;

    private final DetailBarang detail;

    /**
     * Membuat transaksi barang.
     *
     * @param tanggal tanggal transaksi
     * @param namaBarang nama barang
     * @param detail rincian jumlah, satuan, dan harga
     * @throws IllegalArgumentException jika detail null atau data dasar tidak valid
     */
    protected TransaksiBarang(LocalDate tanggal, String namaBarang, DetailBarang detail) {
        super(tanggal, namaBarang);
        if (detail == null) {
            throw new IllegalArgumentException("Rincian barang tidak boleh kosong.");
        }
        this.detail = detail;
    }

    /**
     * Mengambil rincian barang.
     *
     * @return rincian jumlah, satuan, dan harga
     */
    public DetailBarang getDetail() {
        return detail;
    }

    @Override
    public long getTotal() {
        return detail.getTotal();
    }

    @Override
    public String getRincianJumlah() {
        return detail.formatJumlah();
    }

    @Override
    public String getRincianHarga() {
        return detail.formatHarga();
    }
}
