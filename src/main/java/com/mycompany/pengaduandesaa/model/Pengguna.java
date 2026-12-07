package com.mycompany.pengaduandesaa.model;

import java.io.Serializable;

/**
 * Superclass semua pengguna sistem (warga, kepala dusun, perangkat desa).
 * Atribut dibuat private (encapsulation); password tidak punya getter dan
 * hanya bisa dicocokkan lewat {@link #cekPassword(String)}.
 */
public abstract class Pengguna implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Nilai dusun untuk pengguna yang tidak terikat pada satu dusun. */
    public static final String TANPA_DUSUN = "-";

    /** NIK, dipakai sebagai identitas login. */
    private final String nik;
    /** Nama lengkap. */
    private final String nama;
    /** Dusun pengguna. */
    private final String dusun;
    /** Password tersimpan; tidak punya getter. */
    private String password;

    /**
     * Membuat pengguna baru.
     *
     * @param nik      nomor induk kependudukan (unik)
     * @param nama     nama lengkap
     * @param password password awal
     * @param dusun    dusun tempat tinggal atau bertugas
     */
    protected Pengguna(String nik, String nama, String password, String dusun) {
        this.nik = nik;
        this.nama = nama;
        this.password = password;
        this.dusun = dusun;
    }

    /**
     * Mengambil NIK pengguna.
     *
     * @return NIK pengguna
     */
    public String getNik() {
        return nik;
    }

    /**
     * Mengambil nama lengkap pengguna.
     *
     * @return nama lengkap pengguna
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengambil dusun pengguna, atau {@link #TANPA_DUSUN} bila tidak terikat dusun.
     *
     * @return dusun pengguna, atau {@link #TANPA_DUSUN} bila tidak terikat dusun
     */
    public String getDusun() {
        return dusun;
    }

    /**
     * Mencocokkan password yang diketik dengan password tersimpan.
     *
     * @param input password yang diketik pengguna
     * @return true jika sama persis
     */
    public boolean cekPassword(String input) {
        return password.equals(input);
    }

    /**
     * Mengganti password. Validasi aturan password dilakukan di {@link LayananDesa}.
     *
     * @param passwordBaru password baru
     */
    public void setPassword(String passwordBaru) {
        this.password = passwordBaru;
    }

    /**
     * Mengambil nama peran pengguna, ditentukan oleh masing-masing subclass.
     *
     * @return nama peran pengguna, ditentukan oleh masing-masing subclass
     */
    public abstract String getPeran();
}
