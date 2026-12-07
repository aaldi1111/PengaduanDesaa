package com.mycompany.pengaduandesaa.controller;

import com.mycompany.pengaduandesaa.model.Kepaladusun;
import com.mycompany.pengaduandesaa.model.LayananDesa;
import com.mycompany.pengaduandesaa.model.Pengaduan;
import com.mycompany.pengaduandesaa.view.DashboardKepalaDusunView;
import com.mycompany.pengaduandesaa.view.DialogUi;
import java.util.List;
import java.util.Optional;

/** Mengendalikan dashboard kepala dusun: menyetujui atau menolak laporan dusunnya. */
public class KepalaDusunController extends DashboardController<DashboardKepalaDusunView, Kepaladusun> {

    /**
     * Memasang aksi dashboard kepala dusun dan menampilkan laporan awal.
     *
     * @param view        tampilan dashboard kepala dusun
     * @param layanan     logika bisnis
     * @param kepalaDusun kepala dusun yang sedang login
     * @param navigasi    pengatur perpindahan halaman
     */
    public KepalaDusunController(DashboardKepalaDusunView view, LayananDesa layanan,
                                 Kepaladusun kepalaDusun, NavigasiAplikasi navigasi) {
        super(view, layanan, kepalaDusun, navigasi);
        view.setAksiSetujui(this::setujui);
        view.setAksiTolak(this::tolak);
        segarkan();
    }

    @Override
    protected List<Pengaduan> ambilDaftar() {
        return layanan.cariPengaduanDusun(pengguna, view.getFilterStatus(), view.getKataCari());
    }

    private void setujui() {
        EksekusiAman.jalankan(() -> {
            layanan.setujui(pengguna, view.getPengaduanTerpilih());
            segarkan();
        });
    }

    private void tolak() {
        EksekusiAman.jalankan(() -> {
            Pengaduan terpilih = view.getPengaduanTerpilih();
            layanan.periksaDapatDiverifikasi(pengguna, terpilih);
            Optional<String> alasan = DialogUi.mintaAlasanPenolakan(terpilih.getId());
            if (alasan.isPresent()) {
                layanan.tolak(pengguna, terpilih, alasan.get());
                segarkan();
            }
        });
    }
}
