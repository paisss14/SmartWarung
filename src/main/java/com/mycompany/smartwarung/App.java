package com.mycompany.smartwarung;

import com.mycompany.smartwarung.controller.MainController;
import com.mycompany.smartwarung.model.PenyimpananData;
import com.mycompany.smartwarung.view.MainView;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Titik masuk aplikasi SmartWarung: merangkai View dan Controller, lalu menampilkan jendela.
 */
public class App extends Application {

    private static final String FILE_DATA = "data_smartwarung.dat";
    private static final String JUDUL_JENDELA = "SmartWarung";
    private static final double LEBAR_JENDELA = 900;
    private static final double TINGGI_JENDELA = 760;
    private static final double SISA_LAYAR = 40;

    @Override
    public void start(Stage stage) {
        MainView view = new MainView();
        stage.setTitle(JUDUL_JENDELA);
        double tinggi = Math.min(TINGGI_JENDELA, Screen.getPrimary().getVisualBounds().getHeight() - SISA_LAYAR);
        stage.setScene(new Scene(view.getLayoutUtama(), LEBAR_JENDELA, tinggi));
        stage.show();
        new MainController(view, new PenyimpananData(Path.of(FILE_DATA)));
    }

    /**
     * Menjalankan aplikasi.
     *
     * @param args argumen command line (tidak dipakai)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
