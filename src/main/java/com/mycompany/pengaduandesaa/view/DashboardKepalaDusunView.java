package com.mycompany.pengaduandesaa.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Dashboard kepala dusun: daftar laporan dusunnya dengan tombol Setujui dan Tolak. */
public class DashboardKepalaDusunView extends DashboardView {

    private final Button btnSetujui = new Button("Setujui");
    private final Button btnTolak = new Button("Tolak");

    /**
     * Menyusun dashboard kepala dusun.
     *
     * @param teksSapaan teks di bar atas
     * @param namaDusun  dusun yang dipimpin, untuk judul tabel
     */
    public DashboardKepalaDusunView(String teksSapaan, String namaDusun) {
        super(teksSapaan);
        Label judul = new Label("Laporan dari Dusun " + namaDusun + " (pilih satu baris, lalu Setujui/Tolak)");
        judul.setStyle(GayaUi.GAYA_TEBAL);
        HBox tombol = new HBox(GayaUi.JARAK_KECIL, btnSetujui, btnTolak);
        tombol.setAlignment(Pos.CENTER_LEFT);

        setKonten(new VBox(GayaUi.JARAK, judul, buatPanelFilter(), getTabel(), tombol));
    }

    /**
     * Menentukan aksi saat tombol Setujui diklik.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiSetujui(Runnable aksi) {
        btnSetujui.setOnAction(e -> aksi.run());
    }

    /**
     * Menentukan aksi saat tombol Tolak diklik.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiTolak(Runnable aksi) {
        btnTolak.setOnAction(e -> aksi.run());
    }
}
