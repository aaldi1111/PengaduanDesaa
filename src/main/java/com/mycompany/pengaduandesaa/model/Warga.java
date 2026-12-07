package com.mycompany.pengaduandesaa.model;

/** Warga desa: pengguna yang membuat pengaduan atau aspirasi. */
public class Warga extends Pengguna {

    private static final long serialVersionUID = 1L;

    /**
     * Membuat data warga.
     *
     * @param nik      NIK warga
     * @param nama     nama lengkap
     * @param password password awal
     * @param dusun    dusun tempat tinggal
     */
    public Warga(String nik, String nama, String password, String dusun) {
        super(nik, nama, password, dusun);
    }

    /**
     * Mengembalikan nama peran pengguna.
     *
     * @return "Warga"
     */
    @Override
    public String getPeran() {
        return "Warga";
    }
}
