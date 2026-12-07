package com.mycompany.pengaduandesaa.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Tampilan halaman login. Tidak berisi logika bisnis. */
public class LoginView {

    private final VBox root;
    private final TextField tfNik = new TextField();
    private final PasswordField pfPassword = new PasswordField();
    private final Button btnLogin = new Button("Login");
    private final Button btnDaftar = new Button("Daftar Warga Baru");

    /** Menyusun seluruh komponen halaman login. */
    public LoginView() {
        Label judul = new Label("Sistem Pengaduan & Aspirasi\nMasyarakat Desa");
        judul.setStyle(GayaUi.GAYA_JUDUL_HALAMAN);
        Label subjudul = new Label("dengan Verifikasi Kepala Dusun");
        subjudul.setStyle(GayaUi.GAYA_SUBJUDUL);

        tfNik.setPromptText("Masukkan NIK");
        pfPassword.setPromptText("Masukkan password");

        GridPane form = new GridPane();
        form.setHgap(GayaUi.JARAK_KECIL);
        form.setVgap(GayaUi.JARAK_KECIL);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("NIK"), 0, 0);
        form.add(tfNik, 1, 0);
        form.add(new Label("Password"), 0, 1);
        form.add(pfPassword, 1, 1);

        HBox tombol = new HBox(GayaUi.JARAK_KECIL, btnLogin, btnDaftar);
        tombol.setAlignment(Pos.CENTER);

        root = new VBox(GayaUi.PADDING, judul, subjudul, form, tombol);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(GayaUi.PADDING_HALAMAN));
    }

    /**
     * Mengambil komponen paling luar untuk dipasang ke Scene.
     *
     * @return komponen paling luar untuk dipasang ke Scene
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * Mengambil NIK yang diketik.
     *
     * @return NIK yang diketik
     */
    public String getNik() {
        return tfNik.getText();
    }

    /**
     * Mengambil password yang diketik.
     *
     * @return password yang diketik
     */
    public String getPassword() {
        return pfPassword.getText();
    }

    /**
     * Menentukan aksi saat tombol Login diklik atau Enter ditekan di kolom password.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiLogin(Runnable aksi) {
        btnLogin.setOnAction(e -> aksi.run());
        pfPassword.setOnAction(e -> aksi.run());
    }

    /**
     * Menentukan aksi saat tombol Daftar Warga Baru diklik.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiDaftar(Runnable aksi) {
        btnDaftar.setOnAction(e -> aksi.run());
    }
}
