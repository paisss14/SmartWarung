package com.mycompany.smartwarung.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LaporanKeuanganTest {

    private static final LocalDate TANGGAL = LocalDate.of(2026, 12, 7);

    private LaporanKeuangan laporan;

    @BeforeEach
    void siapkanLaporanKosong() {
        laporan = new LaporanKeuangan();
    }

    private Penjualan penjualan(long total) {
        return new Penjualan(TANGGAL, "Barang", new DetailBarang(1, "pcs", total));
    }

    private Pengeluaran pengeluaran(long total) {
        return new Pengeluaran(TANGGAL, "Stok", new DetailBarang(1, "pcs", total));
    }

    @Test
    void laporanKosongSaldoNolDanInsightSeimbang() {
        assertEquals(0, laporan.getSaldo());
        assertEquals(LaporanKeuangan.INSIGHT_SEIMBANG, laporan.getInsight());
    }

    @Test
    void saldoMenjumlahkanPenjualanDanPemasukanLainDikurangiPengeluaran() {
        laporan.tambah(penjualan(20000));
        laporan.tambah(new PemasukanLain(TANGGAL, "Tambahan modal", 50000));
        laporan.tambah(pengeluaran(30000));

        assertEquals(70000, laporan.getTotalPemasukan());
        assertEquals(30000, laporan.getTotalPengeluaran());
        assertEquals(40000, laporan.getSaldo());
    }

    @Test
    void pemasukanLainDihitungSebagaiPemasukan() {
        laporan.tambah(new PemasukanLain(TANGGAL, "Bonus", 10000));

        assertEquals(10000, laporan.hitungTotal(Arus.MASUK));
        assertEquals(0, laporan.hitungTotal(Arus.KELUAR));
    }

    @Test
    void insightSurplusSaatPemasukanLebihBesar() {
        laporan.tambah(penjualan(20000));
        laporan.tambah(pengeluaran(5000));

        assertEquals(LaporanKeuangan.INSIGHT_SURPLUS, laporan.getInsight());
    }

    @Test
    void insightDefisitSaatPengeluaranLebihBesar() {
        laporan.tambah(penjualan(5000));
        laporan.tambah(pengeluaran(20000));

        assertEquals(LaporanKeuangan.INSIGHT_DEFISIT, laporan.getInsight());
        assertEquals(-15000, laporan.getSaldo());
    }

    @Test
    void insightSeimbangSaatPemasukanSamaDenganPengeluaran() {
        laporan.tambah(penjualan(10000));
        laporan.tambah(pengeluaran(10000));

        assertEquals(LaporanKeuangan.INSIGHT_SEIMBANG, laporan.getInsight());
    }

    @Test
    void hapusMengurangiDaftarDanSaldo() {
        Penjualan satu = penjualan(10000);
        laporan.tambah(satu);
        laporan.tambah(penjualan(5000));

        assertTrue(laporan.hapus(satu));

        assertEquals(1, laporan.getDaftar().size());
        assertEquals(5000, laporan.getSaldo());
    }

    @Test
    void hapusTransaksiYangTidakAdaMengembalikanFalse() {
        assertFalse(laporan.hapus(penjualan(1000)));
    }

    @Test
    void tambahNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> laporan.tambah(null));
    }

    @Test
    void daftarDariLuarTidakBisaDiubah() {
        assertThrows(UnsupportedOperationException.class, () -> laporan.getDaftar().add(penjualan(1000)));
    }

    @Test
    void konstruktorDenganDaftarAwal() {
        LaporanKeuangan dariDaftar = new LaporanKeuangan(List.of(penjualan(1000), pengeluaran(400)));

        assertEquals(600, dariDaftar.getSaldo());
    }

    @Test
    void konstruktorDenganDaftarNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new LaporanKeuangan(null));
    }
}
