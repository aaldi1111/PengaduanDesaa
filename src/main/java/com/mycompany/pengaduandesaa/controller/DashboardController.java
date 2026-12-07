package com.mycompany.pengaduandesaa.controller;

import com.mycompany.pengaduandesaa.model.LayananDesa;
import com.mycompany.pengaduandesaa.model.Pengaduan;
import com.mycompany.pengaduandesaa.model.Pengguna;
import com.mycompany.pengaduandesaa.view.DashboardView;
import com.mycompany.pengaduandesaa.view.DialogUi;
import com.mycompany.pengaduandesaa.view.InputGantiPassword;
import java.util.List;
import javafx.scene.control.Alert;

/**
 * Perilaku bersama semua dashboard: menyegarkan tabel saat filter berubah, ganti password, dan logout.
 * Subclass menambahkan aksi khas perannya.
 *
 * @param <V> jenis tampilan dashboard
 * @param <P> jenis pengguna yang sedang login
 */
public abstract class DashboardController<V extends DashboardView, P extends Pengguna> {

    /** Tampilan yang dikendalikan. */
    protected final V view;
    /** Logika bisnis. */
    protected final LayananDesa layanan;
    /** Pengguna yang sedang login. */
    protected final P pengguna;

    /**
     * Memasang aksi yang berlaku untuk semua dashboard.
     *
     * @param view     tampilan dashboard
     * @param layanan  logika bisnis
     * @param pengguna pengguna yang sedang login
     * @param navigasi pengatur perpindahan halaman
     */
    protected DashboardController(V view, LayananDesa layanan, P pengguna, NavigasiAplikasi navigasi) {
        this.view = view;
        this.layanan = layanan;
        this.pengguna = pengguna;
        view.setAksiFilter(this::segarkan);
        view.setAksiGantiPassword(this::gantiPassword);
        view.setAksiLogout(navigasi::tampilLogin);
    }

    /**
     * Mengambil laporan yang ditampilkan di tabel sesuai peran dan filter saat ini.
     *
     * @return laporan yang ditampilkan di tabel sesuai peran dan filter saat ini
     */
    protected abstract List<Pengaduan> ambilDaftar();

    /** Memuat ulang tabel dari Model. Subclass dapat menambah pembaruan tampilan lain. */
    protected void segarkan() {
        view.tampilkanDaftar(ambilDaftar());
    }

    private void gantiPassword() {
        DialogUi.mintaGantiPassword().ifPresent(this::prosesGantiPassword);
    }

    private void prosesGantiPassword(InputGantiPassword input) {
        EksekusiAman.jalankan(() -> {
            layanan.gantiPassword(pengguna, input.lama(), input.baru(), input.ulangi());
            DialogUi.tampilkanPesan(Alert.AlertType.INFORMATION, "Berhasil", "Password berhasil diganti.");
        });
    }
}
