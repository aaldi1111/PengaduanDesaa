package com.mycompany.pengaduandesaa.view;

import com.mycompany.pengaduandesaa.model.AturanDesa;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Tampilan halaman pendaftaran warga baru. Tidak berisi logika bisnis. */
public class DaftarView {

    private final VBox root;
    private final TextField tfNik = new TextField();
    private final TextField tfNama = new TextField();
    private final PasswordField pfPassword = new PasswordField();
    private final ComboBox<String> cbDusun =
            new ComboBox<>(FXCollections.observableArrayList(AturanDesa.DAFTAR_DUSUN));
    private final Button btnDaftar = new Button("Daftar");
    private final Button btnKembali = new Button("Kembali");

    /** Menyusun seluruh komponen halaman pendaftaran. */
    public DaftarView() {
        Label judul = new Label("Daftar Warga Baru");
        judul.setStyle(GayaUi.GAYA_JUDUL_FORM);

        tfNik.setPromptText("Angka saja");
        cbDusun.setPromptText("Pilih dusun");
        cbDusun.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(GayaUi.JARAK_KECIL);
        form.setVgap(GayaUi.JARAK_KECIL);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("NIK"), 0, 0);
        form.add(tfNik, 1, 0);
        form.add(new Label("Nama"), 0, 1);
        form.add(tfNama, 1, 1);
        form.add(new Label("Password"), 0, 2);
        form.add(pfPassword, 1, 2);
        form.add(new Label("Dusun"), 0, 3);
        form.add(cbDusun, 1, 3);

        HBox tombol = new HBox(GayaUi.JARAK_KECIL, btnDaftar, btnKembali);
        tombol.setAlignment(Pos.CENTER);

        root = new VBox(GayaUi.PADDING, judul, form, tombol);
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
     * Mengambil nama yang diketik.
     *
     * @return nama yang diketik
     */
    public String getNama() {
        return tfNama.getText();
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
     * Mengambil dusun yang dipilih, atau null jika belum memilih.
     *
     * @return dusun yang dipilih, atau null jika belum memilih
     */
    public String getDusun() {
        return cbDusun.getValue();
    }

    /**
     * Menentukan aksi saat tombol Daftar diklik.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiDaftar(Runnable aksi) {
        btnDaftar.setOnAction(e -> aksi.run());
    }

    /**
     * Menentukan aksi saat tombol Kembali diklik.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiKembali(Runnable aksi) {
        btnKembali.setOnAction(e -> aksi.run());
    }
}
