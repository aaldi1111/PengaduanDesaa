package com.mycompany.pengaduandesaa.model;

/** Perangkat desa: menindaklanjuti laporan yang sudah diverifikasi. */
public class Perangkatdesa extends Pengguna {

    private static final long serialVersionUID = 1L;

    /** Jabatan di pemerintahan desa. */
    private final String jabatan;

    /**
     * Membuat data perangkat desa.
     *
     * @param nik      NIK perangkat desa
     * @param nama     nama lengkap
     * @param password password awal
     * @param jabatan  jabatan di pemerintahan desa
     */
    public Perangkatdesa(String nik, String nama, String password, String jabatan) {
        super(nik, nama, password, TANPA_DUSUN);
        this.jabatan = jabatan;
    }

    /**
     * Mengambil jabatan perangkat desa.
     *
     * @return jabatan perangkat desa
     */
    public String getJabatan() {
        return jabatan;
    }

    /**
     * Mengembalikan nama peran pengguna.
     *
     * @return "Perangkat Desa" beserta jabatannya
     */
    @Override
    public String getPeran() {
        return "Perangkat Desa (" + jabatan + ")";
    }
}
