package com.mycompany.smartwarung.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class DetailBarangTest {

    @Test
    void totalJumlahBulat() {
        DetailBarang detail = new DetailBarang(10, "pcs", 2000);

        assertEquals(20000, detail.getTotal());
    }

    @Test
    void totalJumlahDesimal() {
        DetailBarang detail = new DetailBarang(0.5, "kg", 15000);

        assertEquals(7500, detail.getTotal());
    }

    @Test
    void totalDibulatkanKeRupiahTerdekat() {
        DetailBarang detail = new DetailBarang(0.25, "kg", 15001);

        assertEquals(3750, detail.getTotal());
    }

    @Test
    void formatJumlahBulatTanpaDesimal() {
        assertEquals("10 pcs", new DetailBarang(10, "pcs", 2000).formatJumlah());
    }

    @Test
    void formatJumlahDesimal() {
        assertEquals("0.5 kg", new DetailBarang(0.5, "kg", 15000).formatJumlah());
    }

    @Test
    void formatHargaMemakaiSatuan() {
        assertEquals("Rp 15.000/kg", new DetailBarang(1, "kg", 15000).formatHarga());
    }

    @Test
    void satuanDipangkasSpasi() {
        assertEquals("kg", new DetailBarang(1, "  kg  ", 15000).getSatuan());
    }

    @Test
    void batasMaksimumMasihDiterima() {
        DetailBarang detail = new DetailBarang(DetailBarang.MAKS_JUMLAH, "pcs", DetailBarang.MAKS_HARGA);

        assertEquals(1_000_000_000_000_000L, detail.getTotal());
    }

    @Test
    void jumlahNolDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new DetailBarang(0, "pcs", 1000));
    }

    @Test
    void jumlahNegatifDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new DetailBarang(-1, "pcs", 1000));
    }

    @Test
    void jumlahBukanAngkaDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new DetailBarang(Double.NaN, "pcs", 1000));
        assertThrows(IllegalArgumentException.class, () -> new DetailBarang(Double.POSITIVE_INFINITY, "pcs", 1000));
    }

    @Test
    void jumlahMelebihiBatasDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> new DetailBarang(DetailBarang.MAKS_JUMLAH + 1, "pcs", 1000));
    }

    @Test
    void satuanKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new DetailBarang(1, "   ", 1000));
        assertThrows(IllegalArgumentException.class, () -> new DetailBarang(1, null, 1000));
    }

    @Test
    void hargaNolDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new DetailBarang(1, "pcs", 0));
    }

    @Test
    void hargaMelebihiBatasDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> new DetailBarang(1, "pcs", DetailBarang.MAKS_HARGA + 1));
    }
}
