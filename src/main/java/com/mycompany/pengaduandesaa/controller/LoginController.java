package com.mycompany.pengaduandesaa.controller;

import com.mycompany.pengaduandesaa.model.LayananDesa;
import com.mycompany.pengaduandesaa.model.Pengguna;
import com.mycompany.pengaduandesaa.view.LoginView;

/** Menghubungkan {@link LoginView} dengan {@link LayananDesa}: memproses login dan pindah halaman. */
public class LoginController {

    private final LoginView view;
    private final LayananDesa layanan;
    private final NavigasiAplikasi navigasi;

    /**
     * Memasang aksi tombol pada halaman login.
     *
     * @param view     tampilan login
     * @param layanan  logika bisnis
     * @param navigasi pengatur perpindahan halaman
     */
    public LoginController(LoginView view, LayananDesa layanan, NavigasiAplikasi navigasi) {
        this.view = view;
        this.layanan = layanan;
        this.navigasi = navigasi;
        view.setAksiLogin(this::login);
        view.setAksiDaftar(navigasi::tampilDaftar);
    }

    private void login() {
        EksekusiAman.jalankan(() -> {
            Pengguna pengguna = layanan.login(view.getNik(), view.getPassword());
            navigasi.tampilDashboard(pengguna);
        });
    }
}
