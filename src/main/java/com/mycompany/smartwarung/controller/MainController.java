package com.mycompany.smartwarung.controller;

import com.mycompany.smartwarung.model.DetailBarang;
import com.mycompany.smartwarung.model.FormatRupiah;
import com.mycompany.smartwarung.model.LaporanKeuangan;
import com.mycompany.smartwarung.model.PenyimpananData;
import com.mycompany.smartwarung.model.Transaksi;
import com.mycompany.smartwarung.view.MainView;
import java.io.IOException;
import java.util.function.Supplier;
import javafx.beans.value.ChangeListener;

/**
 * Penghubung antara tampilan ({@link MainView}) dan data ({@link LaporanKeuangan}).
 * Menangkap aksi user, meminta model memproses, lalu memperbarui tampilan.
 */
public class MainController {

    private final MainView view;
    private final PenyimpananData penyimpanan;
    private final PembuatTransaksi pembuat = new PembuatTransaksi();
    private final LaporanKeuangan laporan;

    /**
     * Menyambungkan view dengan model, memuat data tersimpan, dan memasang event handler.
     *
     * @param view tampilan utama yang dikendalikan
     * @param penyimpanan tempat data dibaca dan ditulis
     */
    public MainController(MainView view, PenyimpananData penyimpanan) {
        this.view = view;
        this.penyimpanan = penyimpanan;
        this.laporan = muatLaporan();
        pasangEvent();
        segarkanTampilan();
    }

    private LaporanKeuangan muatLaporan() {
        try {
            return new LaporanKeuangan(penyimpanan.muat());
        } catch (IOException e) {
            view.tampilkanError("Data Tidak Terbaca",
                    "Data tersimpan rusak atau tidak cocok. Aplikasi dimulai dengan data kosong.\n" + e.getMessage());
            return new LaporanKeuangan();
        }
    }

    private void pasangEvent() {
        view.getBtnPenjualan().setOnAction(e -> catatPenjualan());
        view.getBtnPengeluaran().setOnAction(e -> catatPengeluaran());
        view.getBtnPemasukanLain().setOnAction(e -> catatPemasukanLain());
        view.getBtnHapus().setOnAction(e -> hapusTerpilih());
        view.getBtnKosongkan().setOnAction(e -> view.kosongkanFormBarang());

        ChangeListener<String> pemantauEstimasi = (sumber, lama, baru) -> perbaruiEstimasi();
        view.getTfJumlah().textProperty().addListener(pemantauEstimasi);
        view.getTfHarga().textProperty().addListener(pemantauEstimasi);
    }

    private void catatPenjualan() {
        catat(() -> pembuat.buatPenjualan(view.getTanggalBarang(), view.getNamaBarang(), this::buatDetailDariForm),
                view::kosongkanFormBarang);
    }

    private void catatPengeluaran() {
        catat(() -> pembuat.buatPengeluaran(view.getTanggalBarang(), view.getNamaBarang(), this::buatDetailDariForm),
                view::kosongkanFormBarang);
    }

    private void catatPemasukanLain() {
        catat(() -> pembuat.buatPemasukanLain(view.getTanggalLain(), view.getKeteranganLain(), view.getNominalLain()),
                view::kosongkanFormLain);
    }

    private DetailBarang buatDetailDariForm() {
        return pembuat.buatDetail(view.getJumlah(), view.getSatuan(), view.getHarga());
    }

    private void catat(Supplier<? extends Transaksi> pembuatTransaksi, Runnable bersihkanForm) {
        try {
            Transaksi transaksi = pembuatTransaksi.get();
            laporan.tambah(transaksi);
            simpan();
            segarkanTampilan();
            bersihkanForm.run();
            view.tampilkanStatus("Tercatat: " + transaksi.getJenis() + " - " + transaksi.getKeterangan()
                    + " = " + FormatRupiah.format(transaksi.getTotal()));
        } catch (IllegalArgumentException e) {
            view.tampilkanPeringatan("Input Tidak Valid", e.getMessage());
        }
    }

    private void hapusTerpilih() {
        Transaksi terpilih = view.getTransaksiTerpilih();
        if (terpilih == null) {
            view.tampilkanInfo("Belum Ada yang Dipilih",
                    "Klik salah satu baris di tabel dulu, lalu tekan Hapus Terpilih.");
            return;
        }
        if (view.konfirmasi("Hapus transaksi \"" + terpilih.getKeterangan() + "\"?")) {
            laporan.hapus(terpilih);
            simpan();
            segarkanTampilan();
            view.tampilkanStatus("Transaksi dihapus.");
        }
    }

    private void perbaruiEstimasi() {
        view.tampilkanEstimasi(pembuat.hitungEstimasi(view.getJumlah(), view.getHarga()).orElse(0));
    }

    private void simpan() {
        try {
            penyimpanan.simpan(laporan.getDaftar());
        } catch (IOException e) {
            view.tampilkanError("Gagal Menyimpan", "Data tidak bisa disimpan ke file: " + e.getMessage());
        }
    }

    private void segarkanTampilan() {
        view.tampilkanDaftar(laporan.getDaftar());
        view.tampilkanRingkasan(laporan.getTotalPemasukan(), laporan.getTotalPengeluaran(),
                laporan.getSaldo(), laporan.getInsight());
    }
}
