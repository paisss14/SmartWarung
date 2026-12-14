package com.mycompany.smartwarung.view;

import com.mycompany.smartwarung.model.FormatRupiah;
import com.mycompany.smartwarung.model.Transaksi;
import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class CatatTransaksiView {

    private static final String SATUAN_AWAL = "pcs";
    private static final String[] DAFTAR_SATUAN = {"pcs", "gram", "kg", "liter", "bungkus", "dus"};

    private final VBox layout = new VBox(12);
    private final Label lblStatus = new Label();
    private final Label lblEstimasi = new Label();

    private final TextField tfTanggalBarang = new TextField();
    private final TextField tfNamaBarang = new TextField();
    private final TextField tfJumlah = new TextField();
    private final ComboBox<String> cbSatuan = new ComboBox<>();
    private final TextField tfHarga = new TextField();

    private final TextField tfTanggalLain = new TextField();
    private final TextField tfKeteranganLain = new TextField();
    private final TextField tfNominalLain = new TextField();

    private final Button btnPenjualan = new Button("Catat Penjualan");
    private final Button btnPengeluaran = new Button("Catat Pengeluaran");
    private final Button btnKosongkan = new Button("Kosongkan Form");
    private final Button btnPemasukanLain = new Button("Catat Pemasukan Lain");

    public CatatTransaksiView() {
        layout.setPadding(new Insets(16));

        Label lblJudul = new Label("Catat Transaksi");

        TabPane tabForm = new TabPane(buatTabBarang(), buatTabPemasukanLain());
        tabForm.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabForm.setMinHeight(Region.USE_PREF_SIZE);

        lblStatus.setWrapText(true);

        layout.getChildren().addAll(lblJudul, tabForm, lblStatus);

        kosongkanFormBarang();
        kosongkanFormLain();
    }

    public Parent getLayout() {
        return layout;
    }

    public Button getBtnPenjualan() {
        return btnPenjualan;
    }

    public Button getBtnPengeluaran() {
        return btnPengeluaran;
    }

    public Button getBtnPemasukanLain() {
        return btnPemasukanLain;
    }

    public Button getBtnKosongkan() {
        return btnKosongkan;
    }

    public TextField getTfJumlah() {
        return tfJumlah;
    }

    public TextField getTfHarga() {
        return tfHarga;
    }

    public String getTanggalBarang() {
        return tfTanggalBarang.getText();
    }

    public String getNamaBarang() {
        return tfNamaBarang.getText();
    }

    public String getJumlah() {
        return tfJumlah.getText();
    }

    public String getSatuan() {
        return cbSatuan.getEditor().getText();
    }

    public String getHarga() {
        return tfHarga.getText();
    }

    public String getTanggalLain() {
        return tfTanggalLain.getText();
    }

    public String getKeteranganLain() {
        return tfKeteranganLain.getText();
    }

    public String getNominalLain() {
        return tfNominalLain.getText();
    }

    public void kosongkanFormBarang() {
        tfTanggalBarang.setText(hariIni());
        tfNamaBarang.clear();
        tfJumlah.clear();
        tfHarga.clear();
        cbSatuan.setValue(SATUAN_AWAL);
        tampilkanEstimasi(0);
    }

    public void kosongkanFormLain() {
        tfTanggalLain.setText(hariIni());
        tfKeteranganLain.clear();
        tfNominalLain.clear();
    }

    public void tampilkanEstimasi(long total) {
        lblEstimasi.setText(FormatRupiah.format(total));
    }

    public void tampilkanStatus(String pesan) {
        lblStatus.setText(pesan);
    }

    private String hariIni() {
        return LocalDate.now().format(Transaksi.FORMAT_TANGGAL);
    }

    private GridPane buatGridForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        ColumnConstraints kolomLabel = new ColumnConstraints();
        ColumnConstraints kolomIsi = new ColumnConstraints();
        kolomIsi.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(kolomLabel, kolomIsi, new ColumnConstraints(), kolomIsi);
        return form;
    }

    private Tab buatTabBarang() {
        tfNamaBarang.setPromptText("contoh: Gula pasir");
        tfJumlah.setPromptText("contoh: 1, 100, 0.5");
        tfHarga.setPromptText("harga per satuan, angka saja");
        cbSatuan.setEditable(true);
        cbSatuan.getItems().addAll(DAFTAR_SATUAN);
        cbSatuan.setMaxWidth(Double.MAX_VALUE);

        GridPane form = buatGridForm();
        form.add(new Label("Tanggal (dd-mm-yyyy)"), 0, 0);
        form.add(tfTanggalBarang, 1, 0);
        form.add(new Label("Nama Barang"), 2, 0);
        form.add(tfNamaBarang, 3, 0);
        form.add(new Label("Jumlah"), 0, 1);
        form.add(tfJumlah, 1, 1);
        form.add(new Label("Satuan"), 2, 1);
        form.add(cbSatuan, 3, 1);
        form.add(new Label("Harga per Satuan (Rp)"), 0, 2);
        form.add(tfHarga, 1, 2);
        form.add(new Label("Estimasi Total"), 2, 2);
        form.add(lblEstimasi, 3, 2);

        HBox tombol = new HBox(8, btnPenjualan, btnPengeluaran, btnKosongkan);
        VBox isi = new VBox(12, form, tombol);
        isi.setPadding(new Insets(12));
        return new Tab("Penjualan / Pengeluaran Barang", isi);
    }

    private Tab buatTabPemasukanLain() {
        tfKeteranganLain.setPromptText("contoh: Tambahan modal, bonus, titip jual");
        tfNominalLain.setPromptText("nominal, angka saja");

        GridPane form = buatGridForm();
        form.add(new Label("Tanggal (dd-mm-yyyy)"), 0, 0);
        form.add(tfTanggalLain, 1, 0);
        form.add(new Label("Keterangan"), 2, 0);
        form.add(tfKeteranganLain, 3, 0);
        form.add(new Label("Nominal (Rp)"), 0, 1);
        form.add(tfNominalLain, 1, 1);

        VBox isi = new VBox(12, form, new HBox(8, btnPemasukanLain));
        isi.setPadding(new Insets(12));
        return new Tab("Pemasukan Lain (non-penjualan)", isi);
    }
}
