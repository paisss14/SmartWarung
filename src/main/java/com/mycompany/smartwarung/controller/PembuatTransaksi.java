package com.mycompany.smartwarung.controller;

import com.mycompany.smartwarung.model.DetailBarang;
import com.mycompany.smartwarung.model.PemasukanLain;
import com.mycompany.smartwarung.model.Pengeluaran;
import com.mycompany.smartwarung.model.Penjualan;
import com.mycompany.smartwarung.model.Transaksi;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.OptionalLong;
import java.util.function.Supplier;

/**
 * Mengubah teks dari form menjadi objek model, lengkap dengan validasi dan pesan error.
 * Tidak memakai JavaFX sehingga mudah diuji dengan unit test.
 */
public class PembuatTransaksi {

    private static final String SATUAN_SEMENTARA = "-";

    /**
     * Membuat transaksi penjualan dari teks form.
     * Urutan pemeriksaan: tanggal, nama barang, lalu rincian barang.
     *
     * @param tanggalTeks tanggal dengan format dd-MM-yyyy
     * @param namaBarangTeks nama barang
     * @param sumberDetail pembuat rincian barang, dipanggil setelah tanggal dan nama valid
     * @return transaksi penjualan
     * @throws IllegalArgumentException jika ada isian yang tidak valid
     */
    public Penjualan buatPenjualan(String tanggalTeks, String namaBarangTeks, Supplier<DetailBarang> sumberDetail) {
        LocalDate tanggal = parseTanggal(tanggalTeks);
        String namaBarang = wajibIsi(namaBarangTeks, "Nama barang");
        return new Penjualan(tanggal, namaBarang, sumberDetail.get());
    }

    /**
     * Membuat transaksi pengeluaran dari teks form.
     * Urutan pemeriksaan: tanggal, nama barang, lalu rincian barang.
     *
     * @param tanggalTeks tanggal dengan format dd-MM-yyyy
     * @param namaBarangTeks nama barang
     * @param sumberDetail pembuat rincian barang, dipanggil setelah tanggal dan nama valid
     * @return transaksi pengeluaran
     * @throws IllegalArgumentException jika ada isian yang tidak valid
     */
    public Pengeluaran buatPengeluaran(String tanggalTeks, String namaBarangTeks, Supplier<DetailBarang> sumberDetail) {
        LocalDate tanggal = parseTanggal(tanggalTeks);
        String namaBarang = wajibIsi(namaBarangTeks, "Nama barang");
        return new Pengeluaran(tanggal, namaBarang, sumberDetail.get());
    }

    /**
     * Membuat pemasukan lain (bukan dari penjualan) dari teks form.
     *
     * @param tanggalTeks tanggal dengan format dd-MM-yyyy
     * @param keteranganTeks asal atau alasan pemasukan
     * @param nominalTeks nominal berupa angka bulat
     * @return pemasukan lain
     * @throws IllegalArgumentException jika ada isian yang tidak valid
     */
    public PemasukanLain buatPemasukanLain(String tanggalTeks, String keteranganTeks, String nominalTeks) {
        LocalDate tanggal = parseTanggal(tanggalTeks);
        String keterangan = wajibIsi(keteranganTeks, "Keterangan");
        return new PemasukanLain(tanggal, keterangan, parseUang(nominalTeks, "Nominal"));
    }

    /**
     * Membuat rincian barang dari teks form.
     *
     * @param jumlahTeks jumlah, boleh desimal dengan titik atau koma
     * @param satuanTeks satuan barang
     * @param hargaTeks harga per satuan berupa angka bulat
     * @return rincian barang
     * @throws IllegalArgumentException jika ada isian yang tidak valid
     */
    public DetailBarang buatDetail(String jumlahTeks, String satuanTeks, String hargaTeks) {
        double jumlah = parseJumlah(jumlahTeks);
        String satuan = wajibIsi(satuanTeks, "Satuan");
        long harga = parseUang(hargaTeks, "Harga per satuan");
        return new DetailBarang(jumlah, satuan, harga);
    }

    /**
     * Menghitung estimasi total saat user masih mengetik. Tidak melempar exception.
     *
     * @param jumlahTeks jumlah yang diketik
     * @param hargaTeks harga per satuan yang diketik
     * @return total jika kedua isian valid, atau kosong jika belum valid
     */
    public OptionalLong hitungEstimasi(String jumlahTeks, String hargaTeks) {
        try {
            DetailBarang sementara = new DetailBarang(parseJumlah(jumlahTeks), SATUAN_SEMENTARA,
                    parseUang(hargaTeks, "Harga per satuan"));
            return OptionalLong.of(sementara.getTotal());
        } catch (IllegalArgumentException e) {
            return OptionalLong.empty();
        }
    }

    /**
     * Membaca tanggal dengan format dd-MM-yyyy.
     *
     * @param teks tanggal sebagai teks
     * @return tanggal
     * @throws IllegalArgumentException jika kosong, format salah, atau tanggal tidak ada di kalender
     */
    public LocalDate parseTanggal(String teks) {
        String bersih = wajibIsi(teks, "Tanggal");
        try {
            return LocalDate.parse(bersih, Transaksi.FORMAT_TANGGAL);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal salah. Gunakan dd-mm-yyyy, contoh: 14-11-2026.", e);
        }
    }

    private double parseJumlah(String teks) {
        String bersih = wajibIsi(teks, "Jumlah").replace(',', '.');
        try {
            return Double.parseDouble(bersih);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Jumlah harus berupa angka (boleh desimal, contoh: 0.5).", e);
        }
    }

    private long parseUang(String teks, String namaKolom) {
        String bersih = wajibIsi(teks, namaKolom);
        try {
            return Long.parseLong(bersih);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    namaKolom + " harus berupa angka bulat tanpa titik atau koma, contoh: 15000.", e);
        }
    }

    private String wajibIsi(String teks, String namaKolom) {
        if (teks == null || teks.isBlank()) {
            throw new IllegalArgumentException(namaKolom + " wajib diisi.");
        }
        return teks.trim();
    }
}
