package com.mycompany.pengaduandesaa.controller;

import com.mycompany.pengaduandesaa.model.Kepaladusun;
import com.mycompany.pengaduandesaa.model.LayananDesa;
import com.mycompany.pengaduandesaa.model.Pengguna;
import com.mycompany.pengaduandesaa.model.Perangkatdesa;
import com.mycompany.pengaduandesaa.model.Warga;
import com.mycompany.pengaduandesaa.view.DaftarView;
import com.mycompany.pengaduandesaa.view.DashboardKepalaDusunView;
import com.mycompany.pengaduandesaa.view.DashboardPerangkatView;
import com.mycompany.pengaduandesaa.view.DashboardWargaView;
import com.mycompany.pengaduandesaa.view.LoginView;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Mengatur perpindahan halaman: membuat View yang sesuai, memasangkan Controller-nya,
 * lalu menampilkannya di jendela utama.
 */
public class NavigasiAplikasi {

    private static final double LEBAR_FORM = 520;
    private static final double TINGGI_FORM = 400;
    private static final double LEBAR_DASHBOARD = 900;
    private static final double TINGGI_DASHBOARD = 600;

    private final Stage stage;
    private final LayananDesa layanan;

    /**
     * Membuat pengatur navigasi.
     *
     * @param stage   jendela utama aplikasi
     * @param layanan logika bisnis yang dipakai semua halaman
     */
    public NavigasiAplikasi(Stage stage, LayananDesa layanan) {
        this.stage = stage;
        this.layanan = layanan;
    }

    /** Menampilkan halaman login. */
    public void tampilLogin() {
        LoginView view = new LoginView();
        new LoginController(view, layanan, this);
        tampilkan(view.getRoot(), LEBAR_FORM, TINGGI_FORM);
    }

    /** Menampilkan halaman pendaftaran warga baru. */
    public void tampilDaftar() {
        DaftarView view = new DaftarView();
        new DaftarController(view, layanan, this);
        tampilkan(view.getRoot(), LEBAR_FORM, TINGGI_FORM);
    }

    /**
     * Menampilkan dashboard sesuai peran pengguna yang login.
     *
     * @param pengguna pengguna yang berhasil login
     */
    public void tampilDashboard(Pengguna pengguna) {
        if (pengguna instanceof Warga warga) {
            DashboardWargaView view = new DashboardWargaView(sapaan(warga, "Warga - Dusun " + warga.getDusun()));
            new WargaController(view, layanan, warga, this);
            tampilkan(view.getRoot(), LEBAR_DASHBOARD, TINGGI_DASHBOARD);
        } else if (pengguna instanceof Kepaladusun kepalaDusun) {
            DashboardKepalaDusunView view = new DashboardKepalaDusunView(
                    sapaan(kepalaDusun, "Kepala Dusun - Dusun " + kepalaDusun.getDusun()), kepalaDusun.getDusun());
            new KepalaDusunController(view, layanan, kepalaDusun, this);
            tampilkan(view.getRoot(), LEBAR_DASHBOARD, TINGGI_DASHBOARD);
        } else if (pengguna instanceof Perangkatdesa perangkat) {
            DashboardPerangkatView view = new DashboardPerangkatView(sapaan(perangkat, perangkat.getPeran()));
            new PerangkatController(view, layanan, perangkat, this);
            tampilkan(view.getRoot(), LEBAR_DASHBOARD, TINGGI_DASHBOARD);
        }
    }

    private static String sapaan(Pengguna pengguna, String keterangan) {
        return "Halo, " + pengguna.getNama() + "  |  " + keterangan;
    }

    private void tampilkan(Parent root, double lebar, double tinggi) {
        stage.setScene(new Scene(root, lebar, tinggi));
    }
}
