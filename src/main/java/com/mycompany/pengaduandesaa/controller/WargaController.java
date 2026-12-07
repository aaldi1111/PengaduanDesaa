package com.mycompany.pengaduandesaa.controller;

import com.mycompany.pengaduandesaa.model.LayananDesa;
import com.mycompany.pengaduandesaa.model.Pengaduan;
import com.mycompany.pengaduandesaa.model.Warga;
import com.mycompany.pengaduandesaa.view.DashboardWargaView;
import com.mycompany.pengaduandesaa.view.DialogUi;
import java.util.List;
import javafx.scene.control.Alert;

/** Mengendalikan dashboard warga: kirim laporan dan hapus laporan yang masih menunggu. */
public class WargaController extends DashboardController<DashboardWargaView, Warga> {

    /**
     * Memasang aksi dashboard warga dan menampilkan laporan awal.
     *
     * @param view     tampilan dashboard warga
     * @param layanan  logika bisnis
     * @param warga    warga yang sedang login
     * @param navigasi pengatur perpindahan halaman
     */
    public WargaController(DashboardWargaView view, LayananDesa layanan, Warga warga, NavigasiAplikasi navigasi) {
        super(view, layanan, warga, navigasi);
        view.setAksiKirim(this::kirimLaporan);
        view.setAksiHapus(this::hapusLaporan);
        segarkan();
    }

    @Override
    protected List<Pengaduan> ambilDaftar() {
        return layanan.cariPengaduanWarga(pengguna, view.getFilterStatus(), view.getKataCari());
    }

    private void kirimLaporan() {
        EksekusiAman.jalankan(() -> {
            Pengaduan laporan = layanan.kirimPengaduan(pengguna, view.getKategori(), view.getDeskripsi());
            DialogUi.tampilkanPesan(Alert.AlertType.INFORMATION, "Laporan terkirim",
                    "Laporan #" + laporan.getId() + " menunggu verifikasi Kepala Dusun.");
            view.kosongkanForm();
            segarkan();
        });
    }

    private void hapusLaporan() {
        EksekusiAman.jalankan(() -> {
            Pengaduan terpilih = view.getPengaduanTerpilih();
            layanan.periksaDapatDihapus(pengguna, terpilih);
            if (DialogUi.konfirmasiHapus(terpilih.getId())) {
                layanan.hapusPengaduan(pengguna, terpilih);
                segarkan();
            }
        });
    }
}
