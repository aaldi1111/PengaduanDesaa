package com.mycompany.pengaduandesaa.view;

import com.mycompany.pengaduandesaa.model.AturanDesa;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Dashboard warga: form membuat laporan, riwayat laporan, dan tombol hapus. */
public class DashboardWargaView extends DashboardView {

    private static final int BARIS_DESKRIPSI = 3;

    private final ComboBox<String> cbKategori =
            new ComboBox<>(FXCollections.observableArrayList(AturanDesa.DAFTAR_KATEGORI));
    private final TextArea taDeskripsi = new TextArea();
    private final Button btnKirim = new Button("Kirim Laporan");
    private final Button btnHapus = new Button("Hapus Laporan Terpilih");

    /**
     * Menyusun dashboard warga.
     *
     * @param teksSapaan teks di bar atas
     */
    public DashboardWargaView(String teksSapaan) {
        super(teksSapaan);
        cbKategori.setPromptText("Pilih kategori");
        taDeskripsi.setPromptText("Tulis pengaduan atau aspirasi Anda...");
        taDeskripsi.setPrefRowCount(BARIS_DESKRIPSI);
        taDeskripsi.setWrapText(true);

        GridPane form = new GridPane();
        form.setHgap(GayaUi.JARAK_KECIL);
        form.setVgap(GayaUi.JARAK_KECIL);
        form.add(new Label("Kategori"), 0, 0);
        form.add(cbKategori, 1, 0);
        form.add(new Label("Deskripsi"), 0, 1);
        form.add(taDeskripsi, 1, 1);
        form.add(btnKirim, 1, 2);
        GridPane.setHgrow(taDeskripsi, Priority.ALWAYS);

        Label judulRiwayat = new Label("Riwayat & Status Laporan Saya");
        judulRiwayat.setStyle(GayaUi.GAYA_TEBAL);

        setKonten(new VBox(GayaUi.JARAK, form, judulRiwayat, buatPanelFilter(), getTabel(), btnHapus));
    }

    /**
     * Mengambil kategori yang dipilih, atau null jika belum memilih.
     *
     * @return kategori yang dipilih, atau null jika belum memilih
     */
    public String getKategori() {
        return cbKategori.getValue();
    }

    /**
     * Mengambil deskripsi yang diketik.
     *
     * @return deskripsi yang diketik
     */
    public String getDeskripsi() {
        return taDeskripsi.getText();
    }

    /** Mengosongkan form laporan setelah laporan terkirim. */
    public void kosongkanForm() {
        cbKategori.setValue(null);
        taDeskripsi.clear();
    }

    /**
     * Menentukan aksi saat tombol Kirim Laporan diklik.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiKirim(Runnable aksi) {
        btnKirim.setOnAction(e -> aksi.run());
    }

    /**
     * Menentukan aksi saat tombol Hapus Laporan Terpilih diklik.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiHapus(Runnable aksi) {
        btnHapus.setOnAction(e -> aksi.run());
    }
}
