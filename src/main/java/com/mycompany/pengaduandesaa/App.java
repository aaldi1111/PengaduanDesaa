package com.mycompany.pengaduandesaa;

import com.mycompany.pengaduandesaa.controller.NavigasiAplikasi;
import com.mycompany.pengaduandesaa.model.AturanDesa;
import com.mycompany.pengaduandesaa.model.LayananDesa;
import com.mycompany.pengaduandesaa.model.PenyimpananData;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Titik masuk aplikasi Sistem Pengaduan dan Aspirasi Masyarakat Desa.
 * Arsitektur MVC: Model di paket {@code model}, View di {@code view}, Controller di {@code controller}.
 * Kelas ini hanya merangkai ketiganya lalu menampilkan halaman login.
 */
public class App extends Application {

    private static final String JUDUL_JENDELA = "Sistem Pengaduan & Aspirasi Masyarakat Desa";

    /** Dipanggil JavaFX untuk membuat objek aplikasi; tidak ada yang perlu disiapkan di sini. */
    public App() {
        super();
    }

    /**
     * Dipanggil JavaFX saat aplikasi dimulai.
     *
     * @param stage jendela utama
     */
    @Override
    public void start(Stage stage) {
        LayananDesa layanan = new LayananDesa(new PenyimpananData(AturanDesa.NAMA_FILE_DATA));
        layanan.muatAtauIsiDataAwal();

        stage.setTitle(JUDUL_JENDELA);
        new NavigasiAplikasi(stage, layanan).tampilLogin();
        stage.show();
    }

    /**
     * Menjalankan aplikasi.
     *
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
