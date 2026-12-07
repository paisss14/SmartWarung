package com.mycompany.smartwarung.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

public class TransaksiTest {

    private static final LocalDate TANGGAL = LocalDate.of(2026, 12, 7);
    private static final DetailBarang GULA = new DetailBarang(0.5, "kg", 15000);

    @Test
    void penjualanMenghitungTotalDanArusMasuk() {
        Penjualan penjualan = new Penjualan(TANGGAL, "Gula", GULA);

        assertEquals(7500, penjualan.getTotal());
        assertEquals(Arus.MASUK, penjualan.getArus());
        assertEquals("Penjualan", penjualan.getJenis());
    }

    @Test
    void pengeluaranMemilikiArusKeluar() {
        Pengeluaran pengeluaran = new Pengeluaran(TANGGAL, "Beras", new DetailBarang(5, "kg", 12000));

        assertEquals(60000, pengeluaran.getTotal());
        assertEquals(Arus.KELUAR, pengeluaran.getArus());
        assertEquals("Pengeluaran", pengeluaran.getJenis());
    }

    @Test
    void transaksiBarangMenampilkanRincian() {
        Penjualan penjualan = new Penjualan(TANGGAL, "Gula", GULA);

        assertEquals("0.5 kg", penjualan.getRincianJumlah());
        assertEquals("Rp 15.000/kg", penjualan.getRincianHarga());
    }

    @Test
    void pemasukanLainTanpaRincianBarang() {
        PemasukanLain pemasukan = new PemasukanLain(TANGGAL, "Tambahan modal", 500000);

        assertEquals(500000, pemasukan.getTotal());
        assertEquals(Arus.MASUK, pemasukan.getArus());
        assertEquals("Pemasukan Lain", pemasukan.getJenis());
        assertEquals("-", pemasukan.getRincianJumlah());
        assertEquals("-", pemasukan.getRincianHarga());
    }

    @Test
    void tanggalDiformatDdMmYyyy() {
        assertEquals("07-12-2026", new PemasukanLain(TANGGAL, "Bonus", 1000).getTanggalTeks());
    }

    @Test
    void keteranganDipangkasSpasi() {
        assertEquals("Bonus", new PemasukanLain(TANGGAL, "  Bonus  ", 1000).getKeterangan());
    }

    @Test
    void tanggalNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new PemasukanLain(null, "Bonus", 1000));
    }

    @Test
    void keteranganKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new PemasukanLain(TANGGAL, "  ", 1000));
        assertThrows(IllegalArgumentException.class, () -> new Penjualan(TANGGAL, "", GULA));
    }

    @Test
    void detailNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new Penjualan(TANGGAL, "Gula", null));
    }

    @Test
    void nominalNolAtauNegatifDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new PemasukanLain(TANGGAL, "Bonus", 0));
        assertThrows(IllegalArgumentException.class, () -> new PemasukanLain(TANGGAL, "Bonus", -500));
    }

    @Test
    void nominalBatasMaksimumDiterimaLebihDariItuDitolak() {
        assertEquals(PemasukanLain.MAKS_NOMINAL,
                new PemasukanLain(TANGGAL, "Bonus", PemasukanLain.MAKS_NOMINAL).getTotal());
        assertThrows(IllegalArgumentException.class,
                () -> new PemasukanLain(TANGGAL, "Bonus", PemasukanLain.MAKS_NOMINAL + 1));
    }
}
