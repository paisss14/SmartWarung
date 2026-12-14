package com.mycompany.smartwarung.controller;

import com.mycompany.smartwarung.model.DetailBarang;
import com.mycompany.smartwarung.model.FormatRupiah;
import com.mycompany.smartwarung.model.LaporanKeuangan;
import com.mycompany.smartwarung.model.PenyimpananData;
import com.mycompany.smartwarung.model.Transaksi;
import com.mycompany.smartwarung.view.CatatTransaksiView;
import com.mycompany.smartwarung.view.DashboardView;
import com.mycompany.smartwarung.view.LaporanView;
import com.mycompany.smartwarung.view.RiwayatView;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;
import javafx.beans.value.ChangeListener;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;

public class MainController {

    private static final String FILE_LAPORAN = "laporan_smartwarung.txt";

    private final DashboardView dashboardView;
    private final CatatTransaksiView catatView;
    private final RiwayatView riwayatView;
    private final LaporanView laporanView;
    private final PenyimpananData penyimpanan;
    private final PembuatTransaksi pembuat = new PembuatTransaksi();
    private final LaporanKeuangan laporan;

    public MainController(DashboardView dashboardView, CatatTransaksiView catatView,
            RiwayatView riwayatView, LaporanView laporanView, PenyimpananData penyimpanan) {
        this.dashboardView = dashboardView;
        this.catatView = catatView;
        this.riwayatView = riwayatView;
        this.laporanView = laporanView;
        this.penyimpanan = penyimpanan;
        this.laporan = muatLaporan();
        pasangEvent();
        segarkanSemuaHalaman();
    }

    private LaporanKeuangan muatLaporan() {
        try {
            return new LaporanKeuangan(penyimpanan.muat());
        } catch (IOException e) {
            tampilkanAlert(AlertType.ERROR, "Data Tidak Terbaca",
                    "Data tersimpan rusak atau tidak cocok. Aplikasi dimulai dengan data kosong.\n" + e.getMessage());
            return new LaporanKeuangan();
        }
    }

    private void pasangEvent() {
        catatView.getBtnPenjualan().setOnAction(e -> catatPenjualan());
        catatView.getBtnPengeluaran().setOnAction(e -> catatPengeluaran());
        catatView.getBtnPemasukanLain().setOnAction(e -> catatPemasukanLain());
        catatView.getBtnKosongkan().setOnAction(e -> catatView.kosongkanFormBarang());

        ChangeListener<String> pemantauEstimasi = (sumber, lama, baru) -> perbaruiEstimasi();
        catatView.getTfJumlah().textProperty().addListener(pemantauEstimasi);
        catatView.getTfHarga().textProperty().addListener(pemantauEstimasi);

        riwayatView.getTfCari().textProperty().addListener((s, l, b) -> segarkanRiwayat());
        riwayatView.getCbJenis().setOnAction(e -> segarkanRiwayat());
        riwayatView.getBtnResetFilter().setOnAction(e -> {
            riwayatView.resetFilter();
            segarkanRiwayat();
        });
        riwayatView.getBtnHapus().setOnAction(e -> hapusTerpilih());

        laporanView.getBtnEkspor().setOnAction(e -> eksporLaporan());
    }

    private void catatPenjualan() {
        catat(() -> pembuat.buatPenjualan(
                catatView.getTanggalBarang(), catatView.getNamaBarang(), this::buatDetailDariForm),
                catatView::kosongkanFormBarang);
    }

    private void catatPengeluaran() {
        catat(() -> pembuat.buatPengeluaran(
                catatView.getTanggalBarang(), catatView.getNamaBarang(), this::buatDetailDariForm),
                catatView::kosongkanFormBarang);
    }

    private void catatPemasukanLain() {
        catat(() -> pembuat.buatPemasukanLain(
                catatView.getTanggalLain(), catatView.getKeteranganLain(), catatView.getNominalLain()),
                catatView::kosongkanFormLain);
    }

    private DetailBarang buatDetailDariForm() {
        return pembuat.buatDetail(catatView.getJumlah(), catatView.getSatuan(), catatView.getHarga());
    }

    private void catat(Supplier<? extends Transaksi> pembuatTransaksi, Runnable bersihkanForm) {
        try {
            Transaksi transaksi = pembuatTransaksi.get();
            laporan.tambah(transaksi);
            simpan();
            segarkanSemuaHalaman();
            bersihkanForm.run();
            catatView.tampilkanStatus("Tercatat: " + transaksi.getJenis() + " - "
                    + transaksi.getKeterangan() + " = " + FormatRupiah.format(transaksi.getTotal()));
        } catch (IllegalArgumentException e) {
            tampilkanAlert(AlertType.WARNING, "Input Tidak Valid", e.getMessage());
        }
    }

    private void hapusTerpilih() {
        Transaksi terpilih = riwayatView.getTransaksiTerpilih();
        if (terpilih == null) {
            tampilkanAlert(AlertType.INFORMATION, "Belum Ada yang Dipilih",
                    "Klik salah satu baris di tabel dulu, lalu tekan Hapus Terpilih.");
            return;
        }
        if (konfirmasi("Hapus transaksi \"" + terpilih.getKeterangan() + "\"?")) {
            laporan.hapus(terpilih);
            simpan();
            segarkanSemuaHalaman();
        }
    }

    private void eksporLaporan() {
        try {
            Path tujuan = Path.of(FILE_LAPORAN);
            penyimpanan.eksporTeks(tujuan, laporan.buatRingkasanTeks());
            laporanView.tampilkanStatus("Laporan tersimpan ke " + tujuan.toAbsolutePath());
            tampilkanAlert(AlertType.INFORMATION, "Ekspor Berhasil",
                    "Laporan berhasil disimpan ke file " + FILE_LAPORAN);
        } catch (IOException e) {
            tampilkanAlert(AlertType.ERROR, "Gagal Ekspor",
                    "Tidak bisa menyimpan laporan: " + e.getMessage());
        }
    }

    private void perbaruiEstimasi() {
        catatView.tampilkanEstimasi(
                pembuat.hitungEstimasi(catatView.getJumlah(), catatView.getHarga()).orElse(0));
    }

    private void simpan() {
        try {
            penyimpanan.simpan(laporan.getDaftar());
        } catch (IOException e) {
            tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                    "Data tidak bisa disimpan ke file: " + e.getMessage());
        }
    }

    private void segarkanSemuaHalaman() {
        dashboardView.tampilkanRingkasan(
                laporan.getTotalPemasukan(),
                laporan.getTotalPengeluaran(),
                laporan.getSaldo(),
                laporan.getInsight(),
                laporan.hitungJumlahByJenis("Penjualan"),
                laporan.hitungJumlahByJenis("Pengeluaran"),
                laporan.hitungJumlahByJenis("Pemasukan Lain"));
        dashboardView.tampilkanTerbaru(laporan.getDaftarTerbaru(5));

        segarkanRiwayat();

        laporanView.tampilkanLaporan(
                laporan.hitungTotalByJenis("Penjualan"),
                laporan.hitungTotalByJenis("Pemasukan Lain"),
                laporan.getTotalPengeluaran(),
                laporan.getRasioPengeluaranPersen(),
                laporan.buatRingkasanTeks());
    }

    private void segarkanRiwayat() {
        List<Transaksi> hasil = laporan.cari(riwayatView.getKataKunci(), riwayatView.getFilterJenis());
        riwayatView.tampilkanDaftar(hasil);
    }

    private void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(judul);
        alert.setContentText(pesan);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }

    private boolean konfirmasi(String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Konfirmasi");
        alert.setHeaderText(null);
        return alert.showAndWait().filter(tombol -> tombol == ButtonType.YES).isPresent();
    }
}
