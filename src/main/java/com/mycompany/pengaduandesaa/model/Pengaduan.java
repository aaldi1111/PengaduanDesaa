package com.mycompany.pengaduandesaa.model;

import java.io.Serializable;

/** Satu laporan pengaduan atau aspirasi dari warga beserta status penanganannya. */
public class Pengaduan implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Status awal: menunggu diperiksa Kepala Dusun. */
    public static final String MENUNGGU = "Menunggu Verifikasi";
    /** Status setelah disetujui Kepala Dusun. */
    public static final String DIVERIFIKASI = "Diverifikasi";
    /** Status jika ditolak Kepala Dusun. */
    public static final String DITOLAK = "Ditolak";
    /** Status saat perangkat desa sedang menangani. */
    public static final String DITANGANI = "Sedang Ditangani";
    /** Status akhir. */
    public static final String SELESAI = "Selesai";

    private static final String CATATAN_AWAL = "-";

    /** Nomor laporan. */
    private final int id;
    /** NIK warga pelapor. */
    private final String nikPelapor;
    /** Dusun asal laporan. */
    private final String dusun;
    /** Kategori laporan. */
    private final String kategori;
    /** Isi laporan. */
    private final String deskripsi;
    /** Status penanganan saat ini. */
    private String status;
    /** Alasan penolakan atau keterangan penanganan. */
    private String catatan;

    /**
     * Membuat laporan baru dengan status {@link #MENUNGGU}.
     *
     * @param id        nomor laporan
     * @param pelapor   warga yang melapor
     * @param kategori  kategori laporan
     * @param deskripsi isi laporan
     */
    public Pengaduan(int id, Warga pelapor, String kategori, String deskripsi) {
        this.id = id;
        this.nikPelapor = pelapor.getNik();
        this.dusun = pelapor.getDusun();
        this.kategori = kategori;
        this.deskripsi = deskripsi;
        this.status = MENUNGGU;
        this.catatan = CATATAN_AWAL;
    }

    /**
     * Mengambil nomor laporan.
     *
     * @return nomor laporan
     */
    public int getId() {
        return id;
    }

    /**
     * Mengambil NIK warga pelapor.
     *
     * @return NIK warga pelapor
     */
    public String getNikPelapor() {
        return nikPelapor;
    }

    /**
     * Mengambil dusun asal laporan.
     *
     * @return dusun asal laporan
     */
    public String getDusun() {
        return dusun;
    }

    /**
     * Mengambil kategori laporan.
     *
     * @return kategori laporan
     */
    public String getKategori() {
        return kategori;
    }

    /**
     * Mengambil isi laporan.
     *
     * @return isi laporan
     */
    public String getDeskripsi() {
        return deskripsi;
    }

    /**
     * Mengambil status laporan saat ini.
     *
     * @return status laporan saat ini
     */
    public String getStatus() {
        return status;
    }

    /**
     * Mengubah status laporan. Aturan perpindahan status dijaga oleh {@link LayananDesa}.
     *
     * @param statusBaru status baru
     */
    public void setStatus(String statusBaru) {
        this.status = statusBaru;
    }

    /**
     * Mengambil catatan terakhir (alasan penolakan atau keterangan penanganan).
     *
     * @return catatan terakhir (alasan penolakan atau keterangan penanganan)
     */
    public String getCatatan() {
        return catatan;
    }

    /**
     * Mengubah catatan laporan.
     *
     * @param catatanBaru catatan baru
     */
    public void setCatatan(String catatanBaru) {
        this.catatan = catatanBaru;
    }

    /**
     * Memeriksa apakah laporan lolos filter status dan kata kunci.
     *
     * @param statusFilter status yang dicari; null atau {@link AturanDesa#SEMUA_STATUS} berarti semua
     * @param kataKunci    kata yang dicari di kategori atau deskripsi; kosong berarti semua
     * @return true jika laporan cocok dengan kedua filter
     */
    public boolean cocokDenganFilter(String statusFilter, String kataKunci) {
        return cocokStatus(statusFilter) && cocokKata(kataKunci);
    }

    private boolean cocokStatus(String statusFilter) {
        return statusFilter == null
                || AturanDesa.SEMUA_STATUS.equals(statusFilter)
                || status.equals(statusFilter);
    }

    private boolean cocokKata(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return true;
        }
        String kata = kataKunci.trim().toLowerCase();
        return deskripsi.toLowerCase().contains(kata) || kategori.toLowerCase().contains(kata);
    }
}
