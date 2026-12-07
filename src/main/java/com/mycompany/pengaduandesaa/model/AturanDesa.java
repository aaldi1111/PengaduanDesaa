package com.mycompany.pengaduandesaa.model;

import java.util.List;

/**
 * Kumpulan konstanta aturan aplikasi pengaduan desa.
 * Dipusatkan di satu tempat agar tidak ada angka atau teks "ajaib" tersebar di kode.
 */
public final class AturanDesa {

    /** Panjang minimal password. */
    public static final int MIN_PANJANG_PASSWORD = 4;

    /** Panjang maksimal NIK (jumlah digit). */
    public static final int MAKS_PANJANG_NIK = 16;

    /** Panjang maksimal deskripsi laporan (jumlah karakter). */
    public static final int MAKS_PANJANG_DESKRIPSI = 500;

    /** Pilihan filter yang berarti "tampilkan semua status". */
    public static final String SEMUA_STATUS = "Semua status";

    /** Nama file tempat data disimpan. */
    public static final String NAMA_FILE_DATA = "data_desa.dat";

    /** Daftar dusun yang dikenal sistem. */
    public static final List<String> DAFTAR_DUSUN = List.of("Pahlawan", "Kedaton");

    /** Daftar kategori laporan. */
    public static final List<String> DAFTAR_KATEGORI =
            List.of("Infrastruktur", "Kebersihan", "Keamanan", "Aspirasi/Lainnya");

    /** Daftar status laporan sesuai urutan alurnya. */
    public static final List<String> DAFTAR_STATUS = List.of(
            Pengaduan.MENUNGGU, Pengaduan.DIVERIFIKASI, Pengaduan.DITOLAK,
            Pengaduan.DITANGANI, Pengaduan.SELESAI);

    private AturanDesa() {
        // class konstanta, tidak untuk dibuat objeknya
    }
}
