package com.mycompany.smartwarung.view;

import com.mycompany.smartwarung.model.Arus;
import com.mycompany.smartwarung.model.FormatRupiah;
import com.mycompany.smartwarung.model.Transaksi;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class DashboardView {

    private final VBox layout = new VBox(12);
    private final Label lblPemasukan = new Label();
    private final Label lblPengeluaran = new Label();
    private final Label lblSaldo = new Label();
    private final Label lblInsight = new Label();
    private final Label lblJmlPenjualan = new Label();
    private final Label lblJmlPengeluaran = new Label();
    private final Label lblJmlLain = new Label();
    private final TableView<Transaksi> tabelTerbaru = new TableView<>();

    public DashboardView() {
        layout.setPadding(new Insets(16));
        layout.setStyle("-fx-background-color: " + Warna.LATAR_HALAMAN + ";");

        Label lblJudul = new Label("Dashboard Keuangan");
        lblJudul.setStyle(Warna.gayaJudulHalaman());

        lblPemasukan.setStyle(Warna.gayaAngka(Warna.MASUK));
        lblPengeluaran.setStyle(Warna.gayaAngka(Warna.KELUAR));
        lblSaldo.setStyle(Warna.gayaAngka(Warna.SALDO));
        lblJmlPenjualan.setStyle(Warna.gayaAngka(Warna.MASUK));
        lblJmlPengeluaran.setStyle(Warna.gayaAngka(Warna.KELUAR));
        lblJmlLain.setStyle(Warna.gayaAngka(Warna.LAIN));

        HBox barisKartuUtama = new HBox(12,
                buatKartu("Total Pemasukan", lblPemasukan, Warna.MASUK, Warna.MASUK_MUDA),
                buatKartu("Total Pengeluaran", lblPengeluaran, Warna.KELUAR, Warna.KELUAR_MUDA),
                buatKartu("Saldo Saat Ini", lblSaldo, Warna.SALDO, Warna.SALDO_MUDA));

        lblInsight.setWrapText(true);
        lblInsight.setMaxWidth(Double.MAX_VALUE);

        HBox barisJumlah = new HBox(12,
                buatKartu("Transaksi Penjualan", lblJmlPenjualan, Warna.MASUK, Warna.MASUK_MUDA),
                buatKartu("Transaksi Pengeluaran", lblJmlPengeluaran, Warna.KELUAR, Warna.KELUAR_MUDA),
                buatKartu("Transaksi Pemasukan Lain", lblJmlLain, Warna.LAIN, Warna.LAIN_MUDA));

        Label lblTerbaru = new Label("5 Transaksi Terbaru");
        lblTerbaru.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + Warna.TEKS_JUDUL + ";");
        siapkanTabelTerbaru();
        VBox.setVgrow(tabelTerbaru, Priority.ALWAYS);

        layout.getChildren().addAll(
                lblJudul, barisKartuUtama, lblInsight, barisJumlah, lblTerbaru, tabelTerbaru);
    }

    public Parent getLayout() {
        return layout;
    }

    public void tampilkanRingkasan(long pemasukan, long pengeluaran, long saldo, String insight,
            long jmlPenjualan, long jmlPengeluaran, long jmlLain) {
        lblPemasukan.setText(FormatRupiah.format(pemasukan));
        lblPengeluaran.setText(FormatRupiah.format(pengeluaran));
        lblSaldo.setText(FormatRupiah.format(saldo));
        lblSaldo.setStyle(Warna.gayaAngka(saldo < 0 ? Warna.KELUAR : Warna.SALDO));
        lblInsight.setText("Smart Financial Insight: " + insight);
        terapkanGayaInsight(saldo);
        lblJmlPenjualan.setText(jmlPenjualan + " data");
        lblJmlPengeluaran.setText(jmlPengeluaran + " data");
        lblJmlLain.setText(jmlLain + " data");
    }

    public void tampilkanTerbaru(List<Transaksi> daftar) {
        tabelTerbaru.setItems(FXCollections.observableArrayList(daftar));
    }

    private void terapkanGayaInsight(long saldo) {
        if (saldo > 0) {
            lblInsight.setStyle(Warna.gayaPesan(Warna.MASUK, Warna.MASUK_MUDA));
        } else if (saldo < 0) {
            lblInsight.setStyle(Warna.gayaPesan(Warna.KELUAR, Warna.KELUAR_MUDA));
        } else {
            lblInsight.setStyle(Warna.gayaPesan(Warna.PERINGATAN, Warna.PERINGATAN_MUDA));
        }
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

    private TableCell<Transaksi, String> buatSelBerwarna(boolean denganTanda) {
        return new TableCell<Transaksi, String>() {
            @Override
            protected void updateItem(String teks, boolean kosong) {
                super.updateItem(teks, kosong);
                Object baris = getTableRow() == null ? null : getTableRow().getItem();
                if (kosong || teks == null || !(baris instanceof Transaksi)) {
                    setText(null);
                    setStyle("");
                    return;
                }
                boolean masuk = ((Transaksi) baris).getArus() == Arus.MASUK;
                String tanda = denganTanda ? (masuk ? "+ " : "- ") : "";
                setText(tanda + teks);
                setStyle("-fx-font-weight: bold; -fx-text-fill: " + (masuk ? Warna.MASUK : Warna.KELUAR) + ";");
            }
        };
    }

    private void siapkanTabelTerbaru() {
        TableColumn<Transaksi, String> kolTanggal = new TableColumn<>("Tanggal");
        kolTanggal.setCellValueFactory(s -> new SimpleStringProperty(s.getValue().getTanggalTeks()));
        kolTanggal.setPrefWidth(100);

        TableColumn<Transaksi, String> kolJenis = new TableColumn<>("Jenis");
        kolJenis.setCellValueFactory(s -> new SimpleStringProperty(s.getValue().getJenis()));
        kolJenis.setCellFactory(kolom -> buatSelBerwarna(false));
        kolJenis.setPrefWidth(130);

        TableColumn<Transaksi, String> kolKet = new TableColumn<>("Barang / Keterangan");
        kolKet.setCellValueFactory(s -> new SimpleStringProperty(s.getValue().getKeterangan()));
        kolKet.setPrefWidth(220);

        TableColumn<Transaksi, String> kolTotal = new TableColumn<>("Total");
        kolTotal.setCellValueFactory(s -> new SimpleStringProperty(FormatRupiah.format(s.getValue().getTotal())));
        kolTotal.setCellFactory(kolom -> buatSelBerwarna(true));
        kolTotal.setPrefWidth(140);

        tabelTerbaru.getColumns().add(kolTanggal);
        tabelTerbaru.getColumns().add(kolJenis);
        tabelTerbaru.getColumns().add(kolKet);
        tabelTerbaru.getColumns().add(kolTotal);
        tabelTerbaru.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelTerbaru.setPlaceholder(new Label("Belum ada transaksi tercatat."));
    }
}