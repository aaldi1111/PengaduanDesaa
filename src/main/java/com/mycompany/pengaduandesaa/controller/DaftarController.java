package com.mycompany.pengaduandesaa.controller;

import com.mycompany.pengaduandesaa.model.LayananDesa;
import com.mycompany.pengaduandesaa.view.DaftarView;
import com.mycompany.pengaduandesaa.view.DialogUi;
import javafx.scene.control.Alert;

/** Menghubungkan {@link DaftarView} dengan {@link LayananDesa}: memproses pendaftaran warga baru. */
public class DaftarController {

    private final DaftarView view;
    private final LayananDesa layanan;
    private final NavigasiAplikasi navigasi;

    /**
     * Memasang aksi tombol pada halaman pendaftaran.
     *
     * @param view     tampilan pendaftaran
     * @param layanan  logika bisnis
     * @param navigasi pengatur perpindahan halaman
     */
    public DaftarController(DaftarView view, LayananDesa layanan, NavigasiAplikasi navigasi) {
        this.view = view;
        this.layanan = layanan;
        this.navigasi = navigasi;
        view.setAksiDaftar(this::daftar);
        view.setAksiKembali(navigasi::tampilLogin);
    }

    private void daftar() {
        EksekusiAman.jalankan(() -> {
            layanan.daftarWarga(view.getNik(), view.getNama(), view.getPassword(), view.getDusun());
            DialogUi.tampilkanPesan(Alert.AlertType.INFORMATION, "Berhasil", "Pendaftaran berhasil. Silakan login.");
            navigasi.tampilLogin();
        });
    }
}
