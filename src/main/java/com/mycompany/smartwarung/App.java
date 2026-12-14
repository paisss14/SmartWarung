package com.mycompany.smartwarung;

import com.mycompany.smartwarung.controller.MainController;
import com.mycompany.smartwarung.model.PenyimpananData;
import com.mycompany.smartwarung.view.CatatTransaksiView;
import com.mycompany.smartwarung.view.DashboardView;
import com.mycompany.smartwarung.view.LaporanView;
import com.mycompany.smartwarung.view.RiwayatView;
import com.mycompany.smartwarung.view.Warna;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class App extends Application {

    private static final String FILE_DATA = "data_smartwarung.dat";
    private static final String JUDUL_JENDELA = "SmartWarung - Pencatatan Keuangan Warung";
    private static final double LEBAR_JENDELA = 1000;
    private static final double TINGGI_JENDELA = 700;
    private static final double SISA_LAYAR = 40;
    private static final String WARNA_NAV = "#2e5a77";
    private static final String WARNA_NAV_AKTIF = "#f4d03f";
    private static final String GAYA_NAV = "-fx-background-color: " + WARNA_NAV + ";"
            + " -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 8 12 8 12;";
    private static final String GAYA_NAV_AKTIF = "-fx-background-color: " + WARNA_NAV_AKTIF + ";"
            + " -fx-text-fill: " + Warna.TEKS_JUDUL + "; -fx-font-weight: bold; -fx-opacity: 1;"
            + " -fx-background-radius: 6; -fx-padding: 8 12 8 12;";

    private final BorderPane root = new BorderPane();
    private final Button navDashboard = new Button("Dashboard");
    private final Button navCatat = new Button("Catat Transaksi");
    private final Button navRiwayat = new Button("Riwayat Transaksi");
    private final Button navLaporan = new Button("Laporan Keuangan");

    @Override
    public void start(Stage stage) {
        DashboardView dashboardView = new DashboardView();
        CatatTransaksiView catatView = new CatatTransaksiView();
        RiwayatView riwayatView = new RiwayatView();
        LaporanView laporanView = new LaporanView();

        PenyimpananData penyimpanan = new PenyimpananData(Path.of(FILE_DATA));
        new MainController(dashboardView, catatView, riwayatView, laporanView, penyimpanan);

        root.setLeft(buatSidebar(dashboardView, catatView, riwayatView, laporanView));
        tampilkanHalaman(navDashboard, dashboardView.getLayout());

        double tinggi = Math.min(TINGGI_JENDELA, Screen.getPrimary().getVisualBounds().getHeight() - SISA_LAYAR);
        stage.setTitle(JUDUL_JENDELA);
        stage.setScene(new Scene(root, LEBAR_JENDELA, tinggi));
        stage.show();
    }

    private VBox buatSidebar(DashboardView dashboardView, CatatTransaksiView catatView,
            RiwayatView riwayatView, LaporanView laporanView) {
        Label lblLogo = new Label("SmartWarung");
        lblLogo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        for (Button btn : new Button[]{navDashboard, navCatat, navRiwayat, navLaporan}) {
            btn.setMaxWidth(Double.MAX_VALUE);
        }

        navDashboard.setOnAction(e -> tampilkanHalaman(navDashboard, dashboardView.getLayout()));
        navCatat.setOnAction(e -> tampilkanHalaman(navCatat, catatView.getLayout()));
        navRiwayat.setOnAction(e -> tampilkanHalaman(navRiwayat, riwayatView.getLayout()));
        navLaporan.setOnAction(e -> tampilkanHalaman(navLaporan, laporanView.getLayout()));

        Region pendorong = new Region();
        VBox.setVgrow(pendorong, Priority.ALWAYS);

        Label lblInfo = new Label("Penyimpanan Lokal\ndata_smartwarung.dat");
        lblInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #aeb6bf;");

        VBox sidebar = new VBox(8, lblLogo, navDashboard, navCatat, navRiwayat, navLaporan, pendorong, lblInfo);
        sidebar.setPadding(new Insets(16));
        sidebar.setPrefWidth(190);
        sidebar.setStyle("-fx-background-color: " + Warna.LATAR_SIDEBAR + ";");
        return sidebar;
    }

    private void tampilkanHalaman(Button tombolAktif, Parent halaman) {
        for (Button btn : new Button[]{navDashboard, navCatat, navRiwayat, navLaporan}) {
            boolean aktif = btn == tombolAktif;
            btn.setDisable(aktif);
            btn.setStyle(aktif ? GAYA_NAV_AKTIF : GAYA_NAV);
        }
        root.setCenter(halaman);
    }

    public static void main(String[] args) {
        launch(args);
    }
}