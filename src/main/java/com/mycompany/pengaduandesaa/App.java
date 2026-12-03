package com.mycompany.pengaduandesaa;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Versi GUI (JavaFX) dari Sistem Informasi Pengaduan dan Aspirasi Masyarakat Desa
 * dengan Verifikasi Kepala Dusun. Memakai class dari versi terminal:
 * Pengguna, Warga, KepalaDusun, PerangkatDesa, Pengaduan.
 */
public class App extends Application {

    private Stage stage;
    private final ArrayList<Pengguna> daftarPengguna = new ArrayList<>();
    private final ArrayList<Pengaduan> daftarPengaduan = new ArrayList<>();
    private int     nomorBerikut = 1;
    private static final String FILE_DATA = "data_pengaduan.dat";

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        // Muat data dari file; kalau belum ada, pakai data awal
        if (!muatData()) {
            daftarPengguna.add(new Warga("111", "Budi ", "111", "Pahlawan"));
            daftarPengguna.add(new Warga("112", "Cecep ", "112", "Kedaton"));
            daftarPengguna.add(new Kepaladusun("121", "Pak Asep", "122", "Pahlawan"));
            daftarPengguna.add(new Kepaladusun("122", "Pak Yanto", "123", "Kedaton"));
            daftarPengguna.add(new Perangkatdesa("1991", "Pak Sukri", "199", "Sekretaris Desa"));
            simpan();
        }
        stage.setOnCloseRequest(e -> simpan());

        stage.setTitle("Sistem Pengaduan & Aspirasi Masyarakat Desa");
        tampilLogin();
        stage.show();
    }

    // =====================================================
    // HALAMAN LOGIN
    // =====================================================
    private void tampilLogin() {
        Label judul = new Label("Sistem Pengaduan & Aspirasi\nMasyarakat Desa");
        judul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-alignment: center;");
        Label sub = new Label("dengan Verifikasi Kepala Dusun");
        sub.setStyle("-fx-text-fill: #555555;");

        TextField tfNik = new TextField();
        tfNik.setPromptText("Masukkan NIK");
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Masukkan password");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("NIK"), 0, 0);
        form.add(tfNik, 1, 0);
        form.add(new Label("Password"), 0, 1);
        form.add(pfPass, 1, 1);

        Button btnLogin = new Button("Login");
        Button btnDaftar = new Button("Daftar Warga Baru");
        HBox tombol = new HBox(10, btnLogin, btnDaftar);
        tombol.setAlignment(Pos.CENTER);

        // Event handling: tombol Login
        btnLogin.setOnAction(e -> {
            String nik = tfNik.getText().trim();
            String pass = pfPass.getText();
            if (nik.isEmpty() || pass.isEmpty()) {
                alert(Alert.AlertType.WARNING, "Data belum lengkap", "NIK dan password wajib diisi.");
                return;
            }
            Pengguna user = cariLogin(nik, pass);
            if (user == null) {
                alert(Alert.AlertType.ERROR, "Login gagal", "NIK atau password salah.");
                return;
            }
            if (user instanceof Warga) tampilWarga((Warga) user);
            else if (user instanceof Kepaladusun) tampilKepaladusun((Kepaladusun) user);
            else tampilPerangkat((Perangkatdesa) user);
        });

        // Event handling: tombol Daftar
        btnDaftar.setOnAction(e -> tampilDaftar());
        pfPass.setOnAction(e -> btnLogin.fire());

        VBox root = new VBox(15, judul, sub, form, tombol);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        stage.setScene(new Scene(root, 520, 400));
    }

    private Pengguna cariLogin(String nik, String pass) {
        for (Pengguna p : daftarPengguna) {
            if (p.getNik().equals(nik) && p.cekPassword(pass)) return p;
        }
        return null;
    }

    // =====================================================
    // HALAMAN DAFTAR WARGA BARU
    // =====================================================
    private void tampilDaftar() {
        Label judul = new Label("Daftar Warga Baru");
        judul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField tfNik = new TextField();
        tfNik.setPromptText("Angka saja");
        TextField tfNama = new TextField();
        PasswordField pfPass = new PasswordField();
        ComboBox<String> cbDusun = new ComboBox<>(
                FXCollections.observableArrayList("Kedaton", "Pahlawan"));
        cbDusun.setPromptText("Pilih dusun");
        cbDusun.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("NIK"), 0, 0);
        form.add(tfNik, 1, 0);
        form.add(new Label("Nama"), 0, 1);
        form.add(tfNama, 1, 1);
        form.add(new Label("Password"), 0, 2);
        form.add(pfPass, 1, 2);
        form.add(new Label("Dusun"), 0, 3);
        form.add(cbDusun, 1, 3);

        Button btnSimpan = new Button("Daftar");
        Button btnBatal = new Button("Kembali");
        HBox tombol = new HBox(10, btnSimpan, btnBatal);
        tombol.setAlignment(Pos.CENTER);

        btnSimpan.setOnAction(e -> {
            String nik = tfNik.getText().trim();
            String nama = tfNama.getText().trim();
            String pass = pfPass.getText();
            String dusun = cbDusun.getValue();

            // Validasi: kolom kosong
            if (nik.isEmpty() || nama.isEmpty() || pass.isEmpty() || dusun == null) {
                alert(Alert.AlertType.WARNING, "Data belum lengkap", "Semua kolom wajib diisi.");
                return;
            }
            // Validasi: format angka (try-catch)
            try {
                Long.parseLong(nik);
            } catch (NumberFormatException ex) {
                alert(Alert.AlertType.ERROR, "Format salah", "NIK harus berupa angka.");
                return;
            }
            // Validasi: NIK sudah terdaftar
            for (Pengguna p : daftarPengguna) {
                if (p.getNik().equals(nik)) {
                    alert(Alert.AlertType.ERROR, "NIK sudah terdaftar", "Gunakan NIK lain.");
                    return;
                }
            }
            daftarPengguna.add(new Warga(nik, nama, pass, dusun));
            simpan();
            alert(Alert.AlertType.INFORMATION, "Berhasil", "Pendaftaran berhasil. Silakan login.");
            tampilLogin();
        });
        btnBatal.setOnAction(e -> tampilLogin());

        VBox root = new VBox(15, judul, form, tombol);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        stage.setScene(new Scene(root, 520, 400));
    }

    // =====================================================
    // DASHBOARD WARGA
    // =====================================================
    private void tampilWarga(Warga w) {
        ComboBox<String> cbKategori = new ComboBox<>(FXCollections.observableArrayList(
                "Infrastruktur", "Kebersihan", "Keamanan", "Aspirasi/Lainnya"));
        cbKategori.setPromptText("Pilih kategori");
        TextArea taIsi = new TextArea();
        taIsi.setPromptText("Tulis pengaduan atau aspirasi Anda...");
        taIsi.setPrefRowCount(3);
        taIsi.setWrapText(true);
        Button btnKirim = new Button("Kirim Laporan");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Kategori"), 0, 0);
        form.add(cbKategori, 1, 0);
        form.add(new Label("Deskripsi"), 0, 1);
        form.add(taIsi, 1, 1);
        form.add(btnKirim, 1, 2);
        GridPane.setHgrow(taIsi, Priority.ALWAYS);

        TableView<Pengaduan> tabel = buatTabel();
        Runnable muat = () -> tabel.setItems(FXCollections.observableArrayList(
                daftarPengaduan.stream()
                        .filter(p -> p.getNikPelapor().equals(w.getNik()))
                        .collect(Collectors.toList())));
        muat.run();

        // Event handling: kirim laporan
        btnKirim.setOnAction(e -> {
            String kategori = cbKategori.getValue();
            String isi = taIsi.getText().trim();
            if (kategori == null || isi.isEmpty()) {
                alert(Alert.AlertType.WARNING, "Data belum lengkap", "Pilih kategori dan isi deskripsi laporan.");
                return;
            }
            Pengaduan p = new Pengaduan(nomorBerikut++, w.getNik(), w.getDusun(), kategori, isi);
            daftarPengaduan.add(p);
            simpan();
            alert(Alert.AlertType.INFORMATION, "Laporan terkirim",
                    "Laporan #" + p.getId() + " menunggu verifikasi Kepala Dusun.");
            cbKategori.setValue(null);
            taIsi.clear();
            muat.run();
        });

        Label lblRiwayat = new Label("Riwayat & Status Laporan Saya");
        lblRiwayat.setStyle("-fx-font-weight: bold;");
        VBox isi = new VBox(12, form, lblRiwayat, tabel);
        isi.setPadding(new Insets(15));
        VBox.setVgrow(tabel, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setTop(header("Warga - Dusun " + w.getDusun(), w));
        root.setCenter(isi);
        stage.setScene(new Scene(root, 860, 600));
    }

    // =====================================================
    // DASHBOARD KEPALA DUSUN
    // =====================================================
    private void tampilKepaladusun(Kepaladusun kd) {
        TableView<Pengaduan> tabel = buatTabel();
        Runnable muat = () -> tabel.setItems(FXCollections.observableArrayList(
                daftarPengaduan.stream()
                        .filter(p -> p.getDusun().equals(kd.getDusun()))
                        .collect(Collectors.toList())));
        muat.run();

        Button btnSetuju = new Button("Setujui");
        Button btnTolak = new Button("Tolak");
        HBox tombol = new HBox(10, btnSetuju, btnTolak);

        // Event handling: setujui laporan
        btnSetuju.setOnAction(e -> {
            Pengaduan p = tabel.getSelectionModel().getSelectedItem();
            if (!bisaDiverifikasi(p)) return;
            p.setStatus(Pengaduan.DIVERIFIKASI);
            p.setCatatan("Diverifikasi oleh " + kd.getNama());
            simpan();
            alert(Alert.AlertType.INFORMATION, "Berhasil", "Laporan #" + p.getId() + " diteruskan ke perangkat desa.");
            muat.run();
        });

        // Event handling: tolak laporan
        btnTolak.setOnAction(e -> {
            Pengaduan p = tabel.getSelectionModel().getSelectedItem();
            if (!bisaDiverifikasi(p)) return;
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Tolak Laporan");
            dialog.setHeaderText("Laporan #" + p.getId());
            dialog.setContentText("Alasan penolakan:");
            Optional<String> hasil = dialog.showAndWait();
            if (hasil.isEmpty()) return;
            if (hasil.get().trim().isEmpty()) {
                alert(Alert.AlertType.WARNING, "Alasan kosong", "Alasan penolakan wajib diisi.");
                return;
            }
            p.setStatus(Pengaduan.DITOLAK);
            p.setCatatan("Ditolak: " + hasil.get().trim());
            simpan();
            muat.run();
        });

        Label lbl = new Label("Laporan dari Dusun " + kd.getDusun() + " (pilih satu baris, lalu Setujui/Tolak)");
        lbl.setStyle("-fx-font-weight: bold;");
        VBox isi = new VBox(12, lbl, tabel, tombol);
        isi.setPadding(new Insets(15));
        VBox.setVgrow(tabel, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setTop(header("Kepala Dusun - Dusun " + kd.getDusun(), kd));
        root.setCenter(isi);
        stage.setScene(new Scene(root, 860, 560));
    }

    private boolean bisaDiverifikasi(Pengaduan p) {
        if (p == null) {
            alert(Alert.AlertType.WARNING, "Belum memilih", "Pilih dulu satu laporan di tabel.");
            return false;
        }
        if (!p.getStatus().equals(Pengaduan.MENUNGGU)) {
            alert(Alert.AlertType.INFORMATION, "Sudah diproses", "Laporan ini sudah pernah diverifikasi.");
            return false;
        }
        return true;
    }

    // =====================================================
    // DASHBOARD PERANGKAT DESA
    // =====================================================
    private void tampilPerangkat(Perangkatdesa pd) {
        TableView<Pengaduan> tabel = buatTabel();
        Label lblRekap = new Label();
        Runnable muat = () -> {
            tabel.setItems(FXCollections.observableArrayList(daftarPengaduan));
            String[] semua = {Pengaduan.MENUNGGU, Pengaduan.DIVERIFIKASI, Pengaduan.DITOLAK,
                              Pengaduan.DITANGANI, Pengaduan.SELESAI};
            StringBuilder sb = new StringBuilder("Rekap  ");
            for (String st : semua) {
                int jumlah = 0;
                for (Pengaduan p : daftarPengaduan) {
                    if (p.getStatus().equals(st)) jumlah++;
                }
                sb.append(st).append(": ").append(jumlah).append("   ");
            }
            lblRekap.setText(sb.toString());
        };
        muat.run();

        ComboBox<String> cbStatus = new ComboBox<>(FXCollections.observableArrayList(
                Pengaduan.DITANGANI, Pengaduan.SELESAI));
        cbStatus.setPromptText("Status baru");
        TextField tfCatatan = new TextField();
        tfCatatan.setPromptText("Catatan penanganan");
        HBox.setHgrow(tfCatatan, Priority.ALWAYS);
        Button btnUpdate = new Button("Update Status");
        HBox panelUpdate = new HBox(10, cbStatus, tfCatatan, btnUpdate);

        // Event handling: update status penanganan
        btnUpdate.setOnAction(e -> {
            Pengaduan p = tabel.getSelectionModel().getSelectedItem();
            if (p == null) {
                alert(Alert.AlertType.WARNING, "Belum memilih", "Pilih dulu satu laporan di tabel.");
                return;
            }
            String s = p.getStatus();
            if (!s.equals(Pengaduan.DIVERIFIKASI) && !s.equals(Pengaduan.DITANGANI)) {
                alert(Alert.AlertType.WARNING, "Tidak bisa diubah",
                        "Hanya laporan yang sudah diverifikasi dan belum selesai yang bisa diperbarui.");
                return;
            }
            if (cbStatus.getValue() == null || tfCatatan.getText().trim().isEmpty()) {
                alert(Alert.AlertType.WARNING, "Data belum lengkap", "Pilih status baru dan isi catatan penanganan.");
                return;
            }
            p.setStatus(cbStatus.getValue());
            p.setCatatan(tfCatatan.getText().trim());
            simpan();
            tfCatatan.clear();
            cbStatus.setValue(null);
            muat.run();
        });

        Label lbl = new Label("Semua Laporan");
        lbl.setStyle("-fx-font-weight: bold;");
        VBox isi = new VBox(12, lbl, tabel, panelUpdate, lblRekap);
        isi.setPadding(new Insets(15));
        VBox.setVgrow(tabel, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setTop(header(pd.getPeran(), pd));
        root.setCenter(isi);
        stage.setScene(new Scene(root, 900, 580));
    }

    // =====================================================
    // KOMPONEN BERSAMA
    // =====================================================
    private HBox header(String peran, Pengguna user) {
        Label lbl = new Label("Halo, " + user.getNama() + "  |  " + peran);
        lbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnLogout = new Button("Logout");
        btnLogout.setOnAction(e -> tampilLogin());
        HBox bar = new HBox(10, lbl, spacer, btnLogout);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 15, 12, 15));
        bar.setStyle("-fx-background-color: #e8f0fe;");
        return bar;
    }

    private TableView<Pengaduan> buatTabel() {
        TableView<Pengaduan> t = new TableView<>();

        TableColumn<Pengaduan, String> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        cId.setPrefWidth(45);

        TableColumn<Pengaduan, String> cKat = new TableColumn<>("Kategori");
        cKat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKategori()));
        cKat.setPrefWidth(120);

        TableColumn<Pengaduan, String> cDusun = new TableColumn<>("Dusun");
        cDusun.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDusun()));
        cDusun.setPrefWidth(95);

        TableColumn<Pengaduan, String> cIsi = new TableColumn<>("Deskripsi");
        cIsi.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDeskripsi()));
        cIsi.setPrefWidth(230);

        TableColumn<Pengaduan, String> cStatus = new TableColumn<>("Status");
        cStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        cStatus.setPrefWidth(140);

        TableColumn<Pengaduan, String> cCatatan = new TableColumn<>("Catatan");
        cCatatan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCatatan()));
        cCatatan.setPrefWidth(200);

        t.getColumns().add(cId);
        t.getColumns().add(cKat);
        t.getColumns().add(cDusun);
        t.getColumns().add(cIsi);
        t.getColumns().add(cStatus);
        t.getColumns().add(cCatatan);
        t.setPlaceholder(new Label("Belum ada laporan."));
        return t;
    }

    // =====================================================
    // PENYIMPANAN DATA (Object Serialization)
    // =====================================================
    @SuppressWarnings("unchecked")
    private boolean muatData() {
        File f = new File(FILE_DATA);
        if (!f.exists()) return false;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            ArrayList<Pengguna> pengguna = (ArrayList<Pengguna>) in.readObject();
            ArrayList<Pengaduan> laporan = (ArrayList<Pengaduan>) in.readObject();
            daftarPengguna.addAll(pengguna);
            daftarPengaduan.addAll(laporan);
            for (Pengaduan p : daftarPengaduan) {
                if (p.getId() >= nomorBerikut) nomorBerikut = p.getId() + 1;
            }
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Gagal memuat data: " + e.getMessage());
            return false;
        }
    }

    private void simpan() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_DATA))) {
            out.writeObject(daftarPengguna);
            out.writeObject(daftarPengaduan);
        } catch (IOException e) {
            alert(Alert.AlertType.ERROR, "Gagal menyimpan", "Data tidak bisa disimpan: " + e.getMessage());
        }
    }

    private void alert(Alert.AlertType tipe, String judul, String pesan) {
        Alert a = new Alert(tipe);
        a.setTitle(judul);
        a.setHeaderText(null);
        a.setContentText(pesan);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}