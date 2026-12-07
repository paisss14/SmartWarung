package com.mycompany.smartwarung.view;

import com.mycompany.smartwarung.model.FormatRupiah;
import com.mycompany.smartwarung.model.Transaksi;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Tampilan utama SmartWarung. Hanya menyusun komponen visual dan menampilkan data,
 * tanpa logika bisnis. Semua aksi user diteruskan ke controller lewat getter komponen.
 */
public class MainView {

    private static final double JARAK = 12;
    private static final double JARAK_KECIL = 8;
    private static final double PADDING_UTAMA = 16;
    private static final double LEBAR_KARTU = 200;
    private static final double TINGGI_TABEL = 220;
    private static final double TINGGI_TABEL_MIN = 120;
    private static final String SATUAN_AWAL = "pcs";
    private static final String[] DAFTAR_SATUAN = {"pcs", "gram", "kg", "liter", "bungkus", "dus"};

    private static final String WARNA_MASUK = "#1e8449";
    private static final String WARNA_KELUAR = "#c0392b";
    private static final String WARNA_NETRAL = "#2c3e50";
    private static final String GAYA_JUDUL = "-fx-font-size: 22px; -fx-font-weight: bold;";
    private static final String GAYA_TEBAL = "-fx-font-weight: bold;";
    private static final String GAYA_STATUS = "-fx-text-fill: #555555;";
    private static final String GAYA_INSIGHT =
            "-fx-padding: 8; -fx-background-color: #eef3f8; -fx-background-radius: 6;";
    private static final String GAYA_KARTU = "-fx-background-color: #f6f6f6; -fx-background-radius: 6; "
            + "-fx-border-color: #dddddd; -fx-border-radius: 6;";

    private final VBox layoutUtama = new VBox(JARAK);

    private final Label lblPemasukan = new Label();
    private final Label lblPengeluaran = new Label();
    private final Label lblSaldo = new Label();
    private final Label lblInsight = new Label();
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
    private final Button btnHapus = new Button("Hapus Terpilih");

    private final TableView<Transaksi> tabel = new TableView<>();

    /**
     * Menyusun seluruh komponen tampilan.
     */
    public MainView() {
        layoutUtama.setPadding(new Insets(PADDING_UTAMA));

        Label lblJudul = new Label("SmartWarung - Pencatatan Keuangan Warung");
        lblJudul.setStyle(GAYA_JUDUL);

        lblInsight.setWrapText(true);
        lblInsight.setStyle(GAYA_INSIGHT);
        lblInsight.setMaxWidth(Double.MAX_VALUE);
        lblInsight.setMinHeight(Label.USE_PREF_SIZE);
        lblStatus.setStyle(GAYA_STATUS);

        TabPane tabForm = new TabPane(buatTabBarang(), buatTabPemasukanLain());
        tabForm.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabForm.setMinHeight(Region.USE_PREF_SIZE);

        siapkanTabel();
        tabel.setPrefHeight(TINGGI_TABEL);
        tabel.setMinHeight(TINGGI_TABEL_MIN);
        VBox.setVgrow(tabel, Priority.ALWAYS);

        HBox barisHapus = new HBox(btnHapus);
        barisHapus.setAlignment(Pos.CENTER_RIGHT);

        layoutUtama.getChildren().addAll(lblJudul, buatDashboard(), lblInsight, tabForm, lblStatus,
                new Label("Riwayat Transaksi"), tabel, barisHapus);

        kosongkanFormBarang();
        kosongkanFormLain();
    }

    /**
     * Mengambil layout utama untuk dipasang ke Scene.
     *
     * @return layout utama aplikasi
     */
    public Parent getLayoutUtama() {
        return layoutUtama;
    }

    /**
     * Mengambil tombol catat penjualan.
     *
     * @return tombol catat penjualan
     */
    public Button getBtnPenjualan() {
        return btnPenjualan;
    }

    /**
     * Mengambil tombol catat pengeluaran.
     *
     * @return tombol catat pengeluaran
     */
    public Button getBtnPengeluaran() {
        return btnPengeluaran;
    }

    /**
     * Mengambil tombol catat pemasukan lain.
     *
     * @return tombol catat pemasukan lain
     */
    public Button getBtnPemasukanLain() {
        return btnPemasukanLain;
    }

    /**
     * Mengambil tombol hapus transaksi terpilih.
     *
     * @return tombol hapus
     */
    public Button getBtnHapus() {
        return btnHapus;
    }

    /**
     * Mengambil tombol pengosongan form barang.
     *
     * @return tombol kosongkan form
     */
    public Button getBtnKosongkan() {
        return btnKosongkan;
    }

    /**
     * Mengambil kolom jumlah, dipakai controller untuk memantau ketikan.
     *
     * @return kolom jumlah
     */
    public TextField getTfJumlah() {
        return tfJumlah;
    }

    /**
     * Mengambil kolom harga, dipakai controller untuk memantau ketikan.
     *
     * @return kolom harga per satuan
     */
    public TextField getTfHarga() {
        return tfHarga;
    }

    /**
     * Mengambil isian tanggal pada form barang.
     *
     * @return teks tanggal
     */
    public String getTanggalBarang() {
        return tfTanggalBarang.getText();
    }

    /**
     * Mengambil isian nama barang.
     *
     * @return teks nama barang
     */
    public String getNamaBarang() {
        return tfNamaBarang.getText();
    }

    /**
     * Mengambil isian jumlah.
     *
     * @return teks jumlah
     */
    public String getJumlah() {
        return tfJumlah.getText();
    }

    /**
     * Mengambil satuan yang dipilih atau diketik.
     *
     * @return teks satuan
     */
    public String getSatuan() {
        return cbSatuan.getEditor().getText();
    }

    /**
     * Mengambil isian harga per satuan.
     *
     * @return teks harga
     */
    public String getHarga() {
        return tfHarga.getText();
    }

    /**
     * Mengambil isian tanggal pada form pemasukan lain.
     *
     * @return teks tanggal
     */
    public String getTanggalLain() {
        return tfTanggalLain.getText();
    }

    /**
     * Mengambil isian keterangan pemasukan lain.
     *
     * @return teks keterangan
     */
    public String getKeteranganLain() {
        return tfKeteranganLain.getText();
    }

    /**
     * Mengambil isian nominal pemasukan lain.
     *
     * @return teks nominal
     */
    public String getNominalLain() {
        return tfNominalLain.getText();
    }

    /**
     * Mengambil transaksi yang sedang dipilih di tabel.
     *
     * @return transaksi terpilih, atau {@code null} jika belum ada yang dipilih
     */
    public Transaksi getTransaksiTerpilih() {
        return tabel.getSelectionModel().getSelectedItem();
    }

    /**
     * Mengosongkan form penjualan/pengeluaran dan mengembalikan nilai awal.
     */
    public void kosongkanFormBarang() {
        tfTanggalBarang.setText(hariIni());
        tfNamaBarang.clear();
        tfJumlah.clear();
        tfHarga.clear();
        cbSatuan.setValue(SATUAN_AWAL);
        tampilkanEstimasi(0);
    }

    /**
     * Mengosongkan form pemasukan lain dan mengembalikan nilai awal.
     */
    public void kosongkanFormLain() {
        tfTanggalLain.setText(hariIni());
        tfKeteranganLain.clear();
        tfNominalLain.clear();
    }

    /**
     * Menampilkan estimasi total pada form barang.
     *
     * @param total estimasi total dalam Rupiah
     */
    public void tampilkanEstimasi(long total) {
        lblEstimasi.setText(FormatRupiah.format(total));
    }

    /**
     * Mengganti isi tabel riwayat.
     *
     * @param daftar transaksi yang ditampilkan
     */
    public void tampilkanDaftar(List<Transaksi> daftar) {
        tabel.setItems(FXCollections.observableArrayList(daftar));
    }

    /**
     * Menampilkan ringkasan keuangan pada dashboard.
     *
     * @param pemasukan total pemasukan
     * @param pengeluaran total pengeluaran
     * @param saldo saldo saat ini
     * @param insight pesan Smart Financial Insight
     */
    public void tampilkanRingkasan(long pemasukan, long pengeluaran, long saldo, String insight) {
        lblPemasukan.setText(FormatRupiah.format(pemasukan));
        lblPengeluaran.setText(FormatRupiah.format(pengeluaran));
        lblSaldo.setText(FormatRupiah.format(saldo));
        lblSaldo.setStyle(gayaAngka(saldo < 0 ? WARNA_KELUAR : WARNA_MASUK));
        lblInsight.setText("Smart Financial Insight: " + insight);
    }

    /**
     * Menampilkan pesan status singkat di bawah form.
     *
     * @param pesan teks status
     */
    public void tampilkanStatus(String pesan) {
        lblStatus.setText(pesan);
    }

    /**
     * Menampilkan peringatan untuk isian yang tidak valid.
     *
     * @param judul judul jendela
     * @param pesan isi pesan
     */
    public void tampilkanPeringatan(String judul, String pesan) {
        tampilkanAlert(AlertType.WARNING, judul, pesan);
    }

    /**
     * Menampilkan pesan kesalahan.
     *
     * @param judul judul jendela
     * @param pesan isi pesan
     */
    public void tampilkanError(String judul, String pesan) {
        tampilkanAlert(AlertType.ERROR, judul, pesan);
    }

    /**
     * Menampilkan informasi biasa.
     *
     * @param judul judul jendela
     * @param pesan isi pesan
     */
    public void tampilkanInfo(String judul, String pesan) {
        tampilkanAlert(AlertType.INFORMATION, judul, pesan);
    }

    /**
     * Meminta konfirmasi Ya/Tidak dari user.
     *
     * @param pesan pertanyaan konfirmasi
     * @return {@code true} jika user memilih Ya
     */
    public boolean konfirmasi(String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Konfirmasi");
        alert.setHeaderText(null);
        return alert.showAndWait().filter(tombol -> tombol == ButtonType.YES).isPresent();
    }

    private String hariIni() {
        return LocalDate.now().format(Transaksi.FORMAT_TANGGAL);
    }

    private String gayaAngka(String warna) {
        return "-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + warna + ";";
    }

    private HBox buatDashboard() {
        return new HBox(JARAK,
                buatKartu("Total Pemasukan", lblPemasukan, WARNA_MASUK),
                buatKartu("Total Pengeluaran", lblPengeluaran, WARNA_KELUAR),
                buatKartu("Saldo", lblSaldo, WARNA_NETRAL));
    }

    private VBox buatKartu(String judul, Label nilai, String warna) {
        Label lblJudulKartu = new Label(judul);
        nilai.setStyle(gayaAngka(warna));
        VBox kartu = new VBox(4, lblJudulKartu, nilai);
        kartu.setPadding(new Insets(10, 14, 10, 14));
        kartu.setStyle(GAYA_KARTU);
        kartu.setPrefWidth(LEBAR_KARTU);
        kartu.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(kartu, Priority.ALWAYS);
        return kartu;
    }

    private GridPane buatGridForm() {
        GridPane form = new GridPane();
        form.setHgap(JARAK_KECIL + 2);
        form.setVgap(JARAK_KECIL);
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
        lblEstimasi.setStyle(GAYA_TEBAL);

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

        HBox tombol = new HBox(JARAK_KECIL, btnPenjualan, btnPengeluaran, btnKosongkan);
        return buatTab("Penjualan / Pengeluaran Barang", form, tombol);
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

        return buatTab("Pemasukan Lain (non-penjualan)", form, new HBox(JARAK_KECIL, btnPemasukanLain));
    }

    private Tab buatTab(String judul, GridPane form, HBox tombol) {
        VBox isi = new VBox(JARAK, form, tombol);
        isi.setPadding(new Insets(JARAK));
        return new Tab(judul, isi);
    }

    private void siapkanTabel() {
        tabel.getColumns().add(buatKolom("Tanggal", 100, Transaksi::getTanggalTeks));
        tabel.getColumns().add(buatKolom("Jenis", 130, Transaksi::getJenis));
        tabel.getColumns().add(buatKolom("Barang / Keterangan", 190, Transaksi::getKeterangan));
        tabel.getColumns().add(buatKolom("Jumlah", 90, Transaksi::getRincianJumlah));
        tabel.getColumns().add(buatKolom("Harga/Satuan", 120, Transaksi::getRincianHarga));
        tabel.getColumns().add(buatKolom("Total", 130, transaksi -> FormatRupiah.format(transaksi.getTotal())));
        tabel.setPlaceholder(new Label("Belum ada transaksi."));
    }

    private TableColumn<Transaksi, String> buatKolom(String judul, double lebar, Function<Transaksi, String> isi) {
        TableColumn<Transaksi, String> kolom = new TableColumn<>(judul);
        kolom.setCellValueFactory(sel -> new SimpleStringProperty(isi.apply(sel.getValue())));
        kolom.setPrefWidth(lebar);
        return kolom;
    }

    private void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(judul);
        alert.setContentText(pesan);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }
}
