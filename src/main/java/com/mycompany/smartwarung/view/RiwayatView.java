package com.mycompany.smartwarung.view;

import com.mycompany.smartwarung.model.FormatRupiah;
import com.mycompany.smartwarung.model.Transaksi;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class RiwayatView {

    private final VBox layout = new VBox(12);
    private final TextField tfCari = new TextField();
    private final ComboBox<String> cbJenis = new ComboBox<>();
    private final Button btnResetFilter = new Button("Reset Filter");
    private final Button btnHapus = new Button("Hapus Terpilih");
    private final Label lblJumlahData = new Label();
    private final TableView<Transaksi> tabel = new TableView<>();

    public RiwayatView() {
        layout.setPadding(new Insets(16));

        Label lblJudul = new Label("Riwayat Transaksi");

        tfCari.setPromptText("Cari nama barang, keterangan, atau tanggal...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);

        cbJenis.getItems().addAll("Semua", "Penjualan", "Pengeluaran", "Pemasukan Lain");
        cbJenis.setValue("Semua");

        HBox barisFilter = new HBox(8, tfCari, cbJenis, btnResetFilter);
        barisFilter.setAlignment(Pos.CENTER_LEFT);

        siapkanTabel();
        VBox.setVgrow(tabel, Priority.ALWAYS);

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox barisBawah = new HBox(8, lblJumlahData, spacer, btnHapus);
        barisBawah.setAlignment(Pos.CENTER_LEFT);

        layout.getChildren().addAll(lblJudul, barisFilter, tabel, barisBawah);
    }

    public Parent getLayout() {
        return layout;
    }

    public TextField getTfCari() {
        return tfCari;
    }

    public ComboBox<String> getCbJenis() {
        return cbJenis;
    }

    public Button getBtnResetFilter() {
        return btnResetFilter;
    }

    public Button getBtnHapus() {
        return btnHapus;
    }

    public String getKataKunci() {
        return tfCari.getText();
    }

    public String getFilterJenis() {
        return cbJenis.getValue();
    }

    public void resetFilter() {
        tfCari.clear();
        cbJenis.setValue("Semua");
    }

    public Transaksi getTransaksiTerpilih() {
        return tabel.getSelectionModel().getSelectedItem();
    }

    public void tampilkanDaftar(List<Transaksi> daftar) {
        tabel.setItems(FXCollections.observableArrayList(daftar));
        lblJumlahData.setText("Menampilkan " + daftar.size() + " transaksi");
    }

    private void siapkanTabel() {
        tabel.getColumns().add(buatKolom("Tanggal", 100, Transaksi::getTanggalTeks));
        tabel.getColumns().add(buatKolom("Jenis", 130, Transaksi::getJenis));
        tabel.getColumns().add(buatKolom("Barang / Keterangan", 200, Transaksi::getKeterangan));
        tabel.getColumns().add(buatKolom("Jumlah", 90, Transaksi::getRincianJumlah));
        tabel.getColumns().add(buatKolom("Harga/Satuan", 120, Transaksi::getRincianHarga));
        tabel.getColumns().add(buatKolom("Total", 130, t -> FormatRupiah.format(t.getTotal())));
        tabel.setPlaceholder(new Label("Tidak ada transaksi yang sesuai."));
    }

    private TableColumn<Transaksi, String> buatKolom(String judul, double lebar, Function<Transaksi, String> isi) {
        TableColumn<Transaksi, String> kolom = new TableColumn<>(judul);
        kolom.setCellValueFactory(sel -> new SimpleStringProperty(isi.apply(sel.getValue())));
        kolom.setPrefWidth(lebar);
        return kolom;
    }
}
