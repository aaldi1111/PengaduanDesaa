package com.mycompany.pengaduandesaa.view;

import com.mycompany.pengaduandesaa.model.Pengaduan;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Dashboard perangkat desa: semua laporan, form update status, dan rekap per status. */
public class DashboardPerangkatView extends DashboardView {

    private final ComboBox<String> cbStatusBaru =
            new ComboBox<>(FXCollections.observableArrayList(Pengaduan.DITANGANI, Pengaduan.SELESAI));
    private final TextField tfCatatan = new TextField();
    private final Button btnUpdate = new Button("Update Status");
    private final Label lblRekap = new Label();

    /**
     * Menyusun dashboard perangkat desa.
     *
     * @param teksSapaan teks di bar atas
     */
    public DashboardPerangkatView(String teksSapaan) {
        super(teksSapaan);
        cbStatusBaru.setPromptText("Status baru");
        tfCatatan.setPromptText("Catatan penanganan");
        HBox.setHgrow(tfCatatan, Priority.ALWAYS);
        HBox panelUpdate = new HBox(GayaUi.JARAK_KECIL, cbStatusBaru, tfCatatan, btnUpdate);

        Label judul = new Label("Semua Laporan");
        judul.setStyle(GayaUi.GAYA_TEBAL);

        setKonten(new VBox(GayaUi.JARAK, judul, buatPanelFilter(), getTabel(), panelUpdate, lblRekap));
    }

    /**
     * Mengambil status baru yang dipilih, atau null jika belum memilih.
     *
     * @return status baru yang dipilih, atau null jika belum memilih
     */
    public String getStatusBaru() {
        return cbStatusBaru.getValue();
    }

    /**
     * Mengambil catatan penanganan yang diketik.
     *
     * @return catatan penanganan yang diketik
     */
    public String getCatatan() {
        return tfCatatan.getText();
    }

    /** Mengosongkan form update setelah status diperbarui. */
    public void kosongkanFormUpdate() {
        cbStatusBaru.setValue(null);
        tfCatatan.clear();
    }

    /**
     * Menampilkan rekap jumlah laporan per status.
     *
     * @param rekap peta status ke jumlah laporan
     */
    public void tampilkanRekap(Map<String, Long> rekap) {
        StringBuilder teks = new StringBuilder("Rekap  ");
        rekap.forEach((status, jumlah) -> teks.append(status).append(": ").append(jumlah).append("   "));
        lblRekap.setText(teks.toString());
    }

    /**
     * Menentukan aksi saat tombol Update Status diklik.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiUpdate(Runnable aksi) {
        btnUpdate.setOnAction(e -> aksi.run());
    }
}
