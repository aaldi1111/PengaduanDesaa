package com.mycompany.pengaduandesaa.view;

import com.mycompany.pengaduandesaa.model.AturanDesa;
import com.mycompany.pengaduandesaa.model.Pengaduan;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javafx.collections.FXCollections;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Kerangka tampilan dashboard yang dipakai semua peran: bar atas (sapaan, ganti password, logout),
 * filter status, kolom cari, dan tabel laporan. Subclass menambahkan bagian yang khas untuk perannya.
 */
public abstract class DashboardView {

    private static final double LEBAR_KOLOM_ID = 45;
    private static final double LEBAR_KOLOM_KATEGORI = 120;
    private static final double LEBAR_KOLOM_DUSUN = 95;
    private static final double LEBAR_KOLOM_DESKRIPSI = 230;
    private static final double LEBAR_KOLOM_STATUS = 140;
    private static final double LEBAR_KOLOM_CATATAN = 200;

    private final BorderPane root = new BorderPane();
    private final TableView<Pengaduan> tabel = new TableView<>();
    private final ComboBox<String> cbFilterStatus = new ComboBox<>();
    private final TextField tfCari = new TextField();
    private final Button btnGantiPassword = new Button("Ganti Password");
    private final Button btnLogout = new Button("Logout");

    /**
     * Menyusun bar atas, filter, dan tabel.
     *
     * @param teksSapaan teks di bar atas, misalnya "Halo, Budi | Warga - Dusun Pahlawan"
     */
    protected DashboardView(String teksSapaan) {
        root.setTop(buatBarAtas(teksSapaan));
        siapkanFilter();
        siapkanTabel();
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
     * Mengambil laporan yang sedang dipilih di tabel, atau null jika belum memilih.
     *
     * @return laporan yang sedang dipilih di tabel, atau null jika belum memilih
     */
    public Pengaduan getPengaduanTerpilih() {
        return tabel.getSelectionModel().getSelectedItem();
    }

    /**
     * Mengambil status yang dipilih di filter.
     *
     * @return status yang dipilih di filter
     */
    public String getFilterStatus() {
        return cbFilterStatus.getValue();
    }

    /**
     * Mengambil kata kunci di kolom cari.
     *
     * @return kata kunci di kolom cari
     */
    public String getKataCari() {
        return tfCari.getText();
    }

    /**
     * Mengganti isi tabel.
     *
     * @param daftar laporan yang ditampilkan
     */
    public void tampilkanDaftar(List<Pengaduan> daftar) {
        tabel.setItems(FXCollections.observableArrayList(daftar));
    }

    /**
     * Menentukan aksi saat filter status atau kata cari berubah.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiFilter(Runnable aksi) {
        cbFilterStatus.setOnAction(e -> aksi.run());
        tfCari.textProperty().addListener((observable, lama, baru) -> aksi.run());
    }

    /**
     * Menentukan aksi saat tombol Ganti Password diklik.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiGantiPassword(Runnable aksi) {
        btnGantiPassword.setOnAction(e -> aksi.run());
    }

    /**
     * Menentukan aksi saat tombol Logout diklik.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setAksiLogout(Runnable aksi) {
        btnLogout.setOnAction(e -> aksi.run());
    }

    /**
     * Memasang isi halaman. Dipanggil subclass dengan susunan khas perannya.
     *
     * @param konten susunan vertikal yang menempati bagian tengah halaman
     */
    protected final void setKonten(VBox konten) {
        konten.setPadding(new Insets(GayaUi.PADDING));
        VBox.setVgrow(tabel, Priority.ALWAYS);
        root.setCenter(konten);
    }

    /**
     * Mengambil tabel laporan, untuk disusun subclass ke dalam kontennya.
     *
     * @return tabel laporan, untuk disusun subclass ke dalam kontennya
     */
    protected final TableView<Pengaduan> getTabel() {
        return tabel;
    }

    /**
     * Mengambil baris filter (label, pilihan status, kolom cari).
     *
     * @return baris filter (label, pilihan status, kolom cari)
     */
    protected final HBox buatPanelFilter() {
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        HBox panel = new HBox(GayaUi.JARAK_KECIL, new Label("Filter:"), cbFilterStatus, tfCari);
        panel.setAlignment(Pos.CENTER_LEFT);
        return panel;
    }

    private HBox buatBarAtas(String teksSapaan) {
        Label sapaan = new Label(teksSapaan);
        sapaan.setStyle(GayaUi.GAYA_SAPAAN);
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        HBox bar = new HBox(GayaUi.JARAK_KECIL, sapaan, pengisi, btnGantiPassword, btnLogout);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(GayaUi.PADDING_HEADER_ATAS_BAWAH, GayaUi.PADDING,
                GayaUi.PADDING_HEADER_ATAS_BAWAH, GayaUi.PADDING));
        bar.setStyle(GayaUi.GAYA_HEADER);
        return bar;
    }

    private void siapkanFilter() {
        List<String> pilihan = new ArrayList<>();
        pilihan.add(AturanDesa.SEMUA_STATUS);
        pilihan.addAll(AturanDesa.DAFTAR_STATUS);
        cbFilterStatus.setItems(FXCollections.observableArrayList(pilihan));
        cbFilterStatus.setValue(AturanDesa.SEMUA_STATUS);
        tfCari.setPromptText("Cari kata kunci...");
    }

    private void siapkanTabel() {
        tambahKolom("ID", LEBAR_KOLOM_ID, p -> String.valueOf(p.getId()));
        tambahKolom("Kategori", LEBAR_KOLOM_KATEGORI, Pengaduan::getKategori);
        tambahKolom("Dusun", LEBAR_KOLOM_DUSUN, Pengaduan::getDusun);
        tambahKolom("Deskripsi", LEBAR_KOLOM_DESKRIPSI, Pengaduan::getDeskripsi);
        tambahKolom("Status", LEBAR_KOLOM_STATUS, Pengaduan::getStatus);
        tambahKolom("Catatan", LEBAR_KOLOM_CATATAN, Pengaduan::getCatatan);
        tabel.setPlaceholder(new Label("Belum ada laporan."));
    }

    private void tambahKolom(String judul, double lebar, Function<Pengaduan, String> isi) {
        TableColumn<Pengaduan, String> kolom = new TableColumn<>(judul);
        kolom.setCellValueFactory(sel -> new SimpleStringProperty(isi.apply(sel.getValue())));
        kolom.setPrefWidth(lebar);
        tabel.getColumns().add(kolom);
    }
}
