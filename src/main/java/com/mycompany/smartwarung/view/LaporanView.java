package com.mycompany.smartwarung.view;

import com.mycompany.smartwarung.model.FormatRupiah;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class LaporanView {

    private static final double RASIO_AMAN = 50.0;
    private static final double RASIO_WASPADA = 80.0;

    private static final String GAYA_TOMBOL = "-fx-background-color: " + Warna.SALDO + ";"
            + " -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 18 8 18;";
    private static final String GAYA_PRATINJAU = "-fx-font-family: 'Consolas', 'Monospaced';"
            + " -fx-font-size: 13px; -fx-control-inner-background: white;";

    private final VBox layout = new VBox(12);
    private final Label lblTotalPenjualan = new Label();
    private final Label lblTotalLain = new Label();
    private final Label lblTotalPengeluaran = new Label();
    private final Label lblRasio = new Label();
    private final TextArea taPratinjau = new TextArea();
    private final Button btnEkspor = new Button("Simpan Laporan (.txt)");
    private final Label lblStatus = new Label();

    public LaporanView() {
        layout.setPadding(new Insets(16));
        layout.setStyle("-fx-background-color: " + Warna.LATAR_HALAMAN + ";");

        Label lblJudul = new Label("Laporan & Rekap Keuangan");
        lblJudul.setStyle(Warna.gayaJudulHalaman());

        lblTotalPenjualan.setStyle(Warna.gayaAngka(Warna.MASUK));
        lblTotalLain.setStyle(Warna.gayaAngka(Warna.LAIN));
        lblTotalPengeluaran.setStyle(Warna.gayaAngka(Warna.KELUAR));
        lblRasio.setStyle(Warna.gayaAngka(Warna.PERINGATAN));

        HBox barisKartu = new HBox(12,
                buatKartu("Total Penjualan", lblTotalPenjualan, Warna.MASUK, Warna.MASUK_MUDA),
                buatKartu("Pemasukan Lain", lblTotalLain, Warna.LAIN, Warna.LAIN_MUDA),
                buatKartu("Total Pengeluaran", lblTotalPengeluaran, Warna.KELUAR, Warna.KELUAR_MUDA),
                buatKartu("Rasio Keluar/Masuk", lblRasio, Warna.PERINGATAN, Warna.PERINGATAN_MUDA));

        taPratinjau.setEditable(false);
        taPratinjau.setStyle(GAYA_PRATINJAU);
        VBox.setVgrow(taPratinjau, Priority.ALWAYS);

        btnEkspor.setStyle(GAYA_TOMBOL);
        lblStatus.setStyle("-fx-text-fill: " + Warna.MASUK + "; -fx-font-weight: bold;");
        HBox barisAksi = new HBox(12, btnEkspor, lblStatus);
        barisAksi.setAlignment(Pos.CENTER_LEFT);

        layout.getChildren().addAll(lblJudul, barisKartu, taPratinjau, barisAksi);
    }

    public Parent getLayout() {
        return layout;
    }

    public Button getBtnEkspor() {
        return btnEkspor;
    }

    public void tampilkanLaporan(long totalPenjualan, long totalLain, long totalPengeluaran,
            double rasioPersen, String teksLaporan) {
        lblTotalPenjualan.setText(FormatRupiah.format(totalPenjualan));
        lblTotalLain.setText(FormatRupiah.format(totalLain));
        lblTotalPengeluaran.setText(FormatRupiah.format(totalPengeluaran));
        lblRasio.setText(String.format(Locale.US, "%.1f%%", rasioPersen));
        lblRasio.setStyle(Warna.gayaAngka(warnaRasio(rasioPersen)));
        taPratinjau.setText(teksLaporan);
    }

    public void tampilkanStatus(String pesan) {
        lblStatus.setText(pesan);
    }

    private String warnaRasio(double rasioPersen) {
        if (rasioPersen <= RASIO_AMAN) {
            return Warna.MASUK;
        }
        if (rasioPersen <= RASIO_WASPADA) {
            return Warna.PERINGATAN;
        }
        return Warna.KELUAR;
    }

    private VBox buatKartu(String judul, Label nilai, String warna, String warnaMuda) {
        Label lblJudulKartu = new Label(judul);
        lblJudulKartu.setStyle(Warna.gayaJudulKartu());
        VBox kartu = new VBox(4, lblJudulKartu, nilai);
        kartu.setPadding(new Insets(12));
        kartu.setStyle(Warna.gayaKartu(warna, warnaMuda));
        kartu.setPrefWidth(0);
        kartu.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(kartu, Priority.ALWAYS);
        return kartu;
    }
}