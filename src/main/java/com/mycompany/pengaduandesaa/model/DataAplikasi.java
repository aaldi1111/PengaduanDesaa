package com.mycompany.pengaduandesaa.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Pembungkus seluruh data aplikasi agar bisa disimpan ke file sekaligus (serialization). */
public class DataAplikasi implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Semua pengguna yang disimpan. */
    private final ArrayList<Pengguna> daftarPengguna;
    /** Semua laporan yang disimpan. */
    private final ArrayList<Pengaduan> daftarPengaduan;

    /**
     * Membungkus data yang akan disimpan. Isi kedua daftar disalin.
     *
     * @param daftarPengguna  semua pengguna
     * @param daftarPengaduan semua laporan
     */
    public DataAplikasi(List<Pengguna> daftarPengguna, List<Pengaduan> daftarPengaduan) {
        this.daftarPengguna = new ArrayList<>(daftarPengguna);
        this.daftarPengaduan = new ArrayList<>(daftarPengaduan);
    }

    /**
     * Mengambil salinan daftar pengguna.
     *
     * @return salinan daftar pengguna
     */
    public List<Pengguna> getDaftarPengguna() {
        return new ArrayList<>(daftarPengguna);
    }

    /**
     * Mengambil salinan daftar laporan.
     *
     * @return salinan daftar laporan
     */
    public List<Pengaduan> getDaftarPengaduan() {
        return new ArrayList<>(daftarPengaduan);
    }
}
