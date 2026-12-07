package com.mycompany.smartwarung.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.smartwarung.model.DetailBarang;
import com.mycompany.smartwarung.model.PemasukanLain;
import com.mycompany.smartwarung.model.Pengeluaran;
import com.mycompany.smartwarung.model.Penjualan;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PembuatTransaksiTest {

    private static final String TANGGAL_VALID = "07-12-2026";

    private PembuatTransaksi pembuat;

    @BeforeEach
    void siapkanPembuat() {
        pembuat = new PembuatTransaksi();
    }

    private String pesanError(Runnable aksi) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, aksi::run);
        return error.getMessage();
    }

    @Test
    void buatDetailNormalDenganKomaDesimal() {
        DetailBarang detail = pembuat.buatDetail("0,5", "kg", "15000");

        assertEquals(0.5, detail.getJumlah(), 0.0001);
        assertEquals("kg", detail.getSatuan());
        assertEquals(7500, detail.getTotal());
    }

    @Test
    void buatPenjualanNormal() {
        Penjualan penjualan = pembuat.buatPenjualan(TANGGAL_VALID, " Ciki ",
                () -> pembuat.buatDetail("10", "pcs", "2000"));

        assertEquals("Ciki", penjualan.getKeterangan());
        assertEquals(LocalDate.of(2026, 12, 7), penjualan.getTanggal());
        assertEquals(20000, penjualan.getTotal());
    }

    @Test
    void buatPengeluaranNormal() {
        Pengeluaran pengeluaran = pembuat.buatPengeluaran(TANGGAL_VALID, "Beras",
                () -> pembuat.buatDetail("5", "kg", "12000"));

        assertEquals(60000, pengeluaran.getTotal());
    }

    @Test
    void buatPemasukanLainNormal() {
        PemasukanLain pemasukan = pembuat.buatPemasukanLain(TANGGAL_VALID, "Bonus", "250000");

        assertEquals("Bonus", pemasukan.getKeterangan());
        assertEquals(250000, pemasukan.getTotal());
    }

    @Test
    void tanggalDiperiksaSebelumNamaBarang() {
        String pesan = pesanError(() -> pembuat.buatPenjualan("", "", () -> pembuat.buatDetail("", "", "")));

        assertTrue(pesan.contains("Tanggal"));
    }

    @Test
    void namaBarangKosongDitolakSebelumDetailDiperiksa() {
        String pesan = pesanError(() -> pembuat.buatPenjualan(TANGGAL_VALID, "  ",
                () -> pembuat.buatDetail("", "", "")));

        assertTrue(pesan.contains("Nama barang"));
    }

    @Test
    void jumlahBukanAngkaDitolak() {
        assertTrue(pesanError(() -> pembuat.buatDetail("abc", "pcs", "1000")).contains("Jumlah"));
    }

    @Test
    void jumlahKosongDitolak() {
        assertTrue(pesanError(() -> pembuat.buatDetail("  ", "pcs", "1000")).contains("wajib diisi"));
    }

    @Test
    void jumlahNolDitolakOlehModel() {
        assertThrows(IllegalArgumentException.class, () -> pembuat.buatDetail("0", "pcs", "1000"));
    }

    @Test
    void jumlahNaNDitolak() {
        assertThrows(IllegalArgumentException.class, () -> pembuat.buatDetail("NaN", "pcs", "1000"));
    }

    @Test
    void hargaDenganTitikRibuanDitolak() {
        assertTrue(pesanError(() -> pembuat.buatDetail("1", "pcs", "15.000")).contains("Harga per satuan"));
    }

    @Test
    void hargaNegatifDitolak() {
        assertThrows(IllegalArgumentException.class, () -> pembuat.buatDetail("1", "pcs", "-5"));
    }

    @Test
    void satuanKosongDitolak() {
        assertTrue(pesanError(() -> pembuat.buatDetail("1", "", "1000")).contains("Satuan"));
    }

    @Test
    void tanggalFormatSalahDitolak() {
        assertTrue(pesanError(() -> pembuat.parseTanggal("2026-12-07")).contains("Format tanggal"));
        assertTrue(pesanError(() -> pembuat.parseTanggal("abc")).contains("Format tanggal"));
    }

    @Test
    void tanggalTidakAdaDiKalenderDitolak() {
        assertTrue(pesanError(() -> pembuat.parseTanggal("31-02-2026")).contains("Format tanggal"));
    }

    @Test
    void nominalPemasukanLainBukanAngkaDitolak() {
        assertTrue(pesanError(() -> pembuat.buatPemasukanLain(TANGGAL_VALID, "Bonus", "seratus")).contains("Nominal"));
    }

    @Test
    void keteranganPemasukanLainKosongDitolak() {
        assertTrue(pesanError(() -> pembuat.buatPemasukanLain(TANGGAL_VALID, "", "1000")).contains("Keterangan"));
    }

    @Test
    void estimasiDihitungSaatKeduaIsianValid() {
        assertEquals(7500, pembuat.hitungEstimasi("0,5", "15000").getAsLong());
    }

    @Test
    void estimasiKosongSaatIsianBelumValid() {
        assertFalse(pembuat.hitungEstimasi("", "15000").isPresent());
        assertFalse(pembuat.hitungEstimasi("abc", "15000").isPresent());
        assertFalse(pembuat.hitungEstimasi("1", "15.000").isPresent());
        assertFalse(pembuat.hitungEstimasi("-1", "15000").isPresent());
        assertFalse(pembuat.hitungEstimasi(null, null).isPresent());
    }
}
