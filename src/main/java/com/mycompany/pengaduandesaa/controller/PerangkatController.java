package com.mycompany.pengaduandesaa.controller;

import com.mycompany.pengaduandesaa.model.LayananDesa;
import com.mycompany.pengaduandesaa.model.Pengaduan;
import com.mycompany.pengaduandesaa.model.Perangkatdesa;
import com.mycompany.pengaduandesaa.view.DashboardPerangkatView;
import java.util.List;

/** Mengendalikan dashboard perangkat desa: memperbarui status penanganan dan menampilkan rekap. */
public class PerangkatController extends DashboardController<DashboardPerangkatView, Perangkatdesa> {

    /**
     * Memasang aksi dashboard perangkat desa dan menampilkan laporan awal.
     *
     * @param view      tampilan dashboard perangkat desa
     * @param layanan   logika bisnis
     * @param perangkat perangkat desa yang sedang login
     * @param navigasi  pengatur perpindahan halaman
     */
    public PerangkatController(DashboardPerangkatView view, LayananDesa layanan,
                               Perangkatdesa perangkat, NavigasiAplikasi navigasi) {
        super(view, layanan, perangkat, navigasi);
        view.setAksiUpdate(this::perbaruiStatus);
        segarkan();
    }

    @Override
    protected List<Pengaduan> ambilDaftar() {
        return layanan.cariSemuaPengaduan(view.getFilterStatus(), view.getKataCari());
    }

    @Override
    protected void segarkan() {
        super.segarkan();
        view.tampilkanRekap(layanan.hitungRekapStatus());
    }

    private void perbaruiStatus() {
        EksekusiAman.jalankan(() -> {
            layanan.perbaruiStatus(view.getPengaduanTerpilih(), view.getStatusBaru(), view.getCatatan());
            view.kosongkanFormUpdate();
            segarkan();
        });
    }
}
