package com.mycompany.smartwarung.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PenyimpananDataTest {

    private static final LocalDate TANGGAL = LocalDate.of(2026, 12, 7);

    private Path folder;
    private Path file;
    private PenyimpananData penyimpanan;

    @BeforeEach
    void siapkanFileSementara() throws IOException {
        folder = Files.createTempDirectory("smartwarung-test");
        file = folder.resolve("data.dat");
        penyimpanan = new PenyimpananData(file);
    }

    @AfterEach
    void bersihkanFileSementara() throws IOException {
        Files.deleteIfExists(file);
        Files.deleteIfExists(folder);
    }

    @Test
    void simpanLaluMuatMengembalikanDataYangSama() throws IOException {
        List<Transaksi> asli = List.of(
                new Penjualan(TANGGAL, "Gula", new DetailBarang(0.5, "kg", 15000)),
                new Pengeluaran(TANGGAL, "Beras", new DetailBarang(5, "kg", 12000)),
                new PemasukanLain(TANGGAL, "Tambahan modal", 500000));

        penyimpanan.simpan(asli);
        List<Transaksi> hasil = penyimpanan.muat();

        assertEquals(3, hasil.size());
        assertTrue(hasil.get(0) instanceof Penjualan);
        assertTrue(hasil.get(1) instanceof Pengeluaran);
        assertTrue(hasil.get(2) instanceof PemasukanLain);
        assertEquals(7500, hasil.get(0).getTotal());
        assertEquals("Beras", hasil.get(1).getKeterangan());
        assertEquals(TANGGAL, hasil.get(2).getTanggal());
        assertEquals(500000, hasil.get(2).getTotal());
    }

    @Test
    void muatFileYangBelumAdaMengembalikanDaftarKosong() throws IOException {
        assertTrue(penyimpanan.muat().isEmpty());
    }

    @Test
    void simpanDaftarKosongLaluMuatTetapKosong() throws IOException {
        penyimpanan.simpan(List.of());

        assertTrue(penyimpanan.muat().isEmpty());
    }

    @Test
    void muatFileRusakMelemparIOException() throws IOException {
        Files.write(file, new byte[] {1, 2, 3, 4, 5, 6, 7, 8});

        assertThrows(IOException.class, () -> penyimpanan.muat());
    }
}
