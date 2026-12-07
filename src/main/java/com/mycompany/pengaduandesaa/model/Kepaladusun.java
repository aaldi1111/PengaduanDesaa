package com.mycompany.pengaduandesaa.model;

/** Kepala dusun: memverifikasi laporan warga di dusunnya. */
public class Kepaladusun extends Pengguna {

    private static final long serialVersionUID = 1L;

    /**
     * Membuat data kepala dusun.
     *
     * @param nik      NIK kepala dusun
     * @param nama     nama lengkap
     * @param password password awal
     * @param dusun    dusun yang dipimpin
     */
    public Kepaladusun(String nik, String nama, String password, String dusun) {
        super(nik, nama, password, dusun);
    }

    /**
     * Mengembalikan nama peran pengguna.
     *
     * @return "Kepala Dusun"
     */
    @Override
    public String getPeran() {
        return "Kepala Dusun";
    }
}
