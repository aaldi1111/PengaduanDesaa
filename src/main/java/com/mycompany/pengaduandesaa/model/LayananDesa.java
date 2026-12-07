package com.mycompany.pengaduandesaa.model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Logika bisnis aplikasi pengaduan desa (lapisan Model pada MVC).
 * Semua aturan (validasi, wewenang, perpindahan status) ada di sini, sehingga
 * View dan Controller tidak perlu mengetahui aturannya.
 * Pelanggaran aturan dilaporkan lewat {@link IllegalArgumentException} (input tidak valid)
 * atau {@link IllegalStateException} (aksi tidak diizinkan pada kondisi saat ini).
 */
public class LayananDesa {

    private static final Logger LOGGER = Logger.getLogger(LayananDesa.class.getName());

    private static final String PESAN_PILIH_LAPORAN = "Pilih dulu satu laporan di tabel.";

    private final List<Pengguna> daftarPengguna = new ArrayList<>();
    private final List<Pengaduan> daftarPengaduan = new ArrayList<>();
    private final PenyimpananData penyimpanan;
    private int nomorBerikut = 1;

    /** Membuat layanan tanpa penyimpanan file (data hanya di memori). */
    public LayananDesa() {
        this(null);
    }

    /**
     * Membuat layanan dengan penyimpanan file.
     *
     * @param penyimpanan tempat menyimpan data, atau null jika tidak perlu disimpan
     */
    public LayananDesa(PenyimpananData penyimpanan) {
        this.penyimpanan = penyimpanan;
    }

    // ---------------------------------------------------------------- data awal

    /**
     * Memuat data dari file bila ada dan terbaca; jika tidak, mengisi data awal.
     */
    public void muatAtauIsiDataAwal() {
        if (penyimpanan != null && muatDariFile()) {
            return;
        }
        isiDataAwal();
        simpan();
    }

    private boolean muatDariFile() {
        try {
            Optional<DataAplikasi> data = penyimpanan.muat();
            if (data.isEmpty()) {
                return false;
            }
            daftarPengguna.addAll(data.get().getDaftarPengguna());
            daftarPengaduan.addAll(data.get().getDaftarPengaduan());
            nomorBerikut = daftarPengaduan.stream().mapToInt(Pengaduan::getId).max().orElse(0) + 1;
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Data lama tidak terbaca, memakai data awal", e);
            return false;
        }
    }

    private void isiDataAwal() {
        tambahPengguna(new Warga("111", "Budi", "1111", "Pahlawan"));
        tambahPengguna(new Warga("112", "Cecep", "1112", "Kedaton"));
        tambahPengguna(new Kepaladusun("121", "Pak Asep", "1211", "Pahlawan"));
        tambahPengguna(new Kepaladusun("122", "Pak Yanto", "1222", "Kedaton"));
        tambahPengguna(new Perangkatdesa("1991", "Pak Sukri", "1999", "Sekretaris Desa"));
    }

    // ---------------------------------------------------------------- pengguna

    /**
     * Menambahkan pengguna baru tanpa validasi form (dipakai untuk data awal dan pengujian).
     *
     * @param pengguna pengguna yang ditambahkan
     * @throws IllegalArgumentException jika NIK sudah terdaftar
     */
    public void tambahPengguna(Pengguna pengguna) {
        if (cariPengguna(pengguna.getNik()).isPresent()) {
            throw new IllegalArgumentException("NIK sudah terdaftar.");
        }
        daftarPengguna.add(pengguna);
    }

    /**
     * Memeriksa NIK dan password untuk login.
     *
     * @param nik      NIK yang diketik
     * @param password password yang diketik
     * @return pengguna yang cocok
     * @throws IllegalArgumentException jika kolom kosong atau NIK/password salah
     */
    public Pengguna login(String nik, String password) {
        if (kosong(nik) || kosong(password)) {
            throw new IllegalArgumentException("NIK dan password wajib diisi.");
        }
        return cariPengguna(nik.trim())
                .filter(pengguna -> pengguna.cekPassword(password))
                .orElseThrow(() -> new IllegalArgumentException("NIK atau password salah."));
    }

    /**
     * Mendaftarkan warga baru.
     *
     * @param nik      NIK (angka, maksimal {@link AturanDesa#MAKS_PANJANG_NIK} digit)
     * @param nama     nama lengkap
     * @param password password (minimal {@link AturanDesa#MIN_PANJANG_PASSWORD} karakter)
     * @param dusun    salah satu dari {@link AturanDesa#DAFTAR_DUSUN}
     * @return warga yang berhasil didaftarkan
     * @throws IllegalArgumentException jika ada kolom kosong, format salah, atau NIK sudah terdaftar
     */
    public Warga daftarWarga(String nik, String nama, String password, String dusun) {
        if (kosong(nik) || kosong(nama) || kosong(password) || kosong(dusun)) {
            throw new IllegalArgumentException("Semua kolom wajib diisi.");
        }
        String nikBersih = nik.trim();
        periksaFormatNik(nikBersih);
        periksaPanjangPassword(password);
        if (!AturanDesa.DAFTAR_DUSUN.contains(dusun)) {
            throw new IllegalArgumentException("Dusun tidak dikenal.");
        }
        Warga warga = new Warga(nikBersih, nama.trim(), password, dusun);
        tambahPengguna(warga);
        simpan();
        return warga;
    }

    /**
     * Mengganti password pengguna.
     *
     * @param pengguna     pengguna yang mengganti password
     * @param passwordLama password lama
     * @param passwordBaru password baru
     * @param ulangi       pengulangan password baru
     * @throws IllegalArgumentException jika ada kolom kosong, password lama salah,
     *                                  password baru terlalu pendek, atau pengulangan tidak sama
     */
    public void gantiPassword(Pengguna pengguna, String passwordLama, String passwordBaru, String ulangi) {
        if (kosong(passwordLama) || kosong(passwordBaru) || kosong(ulangi)) {
            throw new IllegalArgumentException("Semua kolom wajib diisi.");
        }
        if (!pengguna.cekPassword(passwordLama)) {
            throw new IllegalArgumentException("Password lama salah.");
        }
        periksaPanjangPassword(passwordBaru);
        if (!passwordBaru.equals(ulangi)) {
            throw new IllegalArgumentException("Password baru dan pengulangannya tidak sama.");
        }
        pengguna.setPassword(passwordBaru);
        simpan();
    }

    // ---------------------------------------------------------------- warga

    /**
     * Membuat laporan baru atas nama warga.
     *
     * @param warga     pelapor
     * @param kategori  salah satu dari {@link AturanDesa#DAFTAR_KATEGORI}
     * @param deskripsi isi laporan (maksimal {@link AturanDesa#MAKS_PANJANG_DESKRIPSI} karakter)
     * @return laporan yang tersimpan, berstatus {@link Pengaduan#MENUNGGU}
     * @throws IllegalArgumentException jika kategori tidak valid atau deskripsi kosong/terlalu panjang
     */
    public Pengaduan kirimPengaduan(Warga warga, String kategori, String deskripsi) {
        if (kategori == null || !AturanDesa.DAFTAR_KATEGORI.contains(kategori)) {
            throw new IllegalArgumentException("Pilih kategori laporan.");
        }
        if (kosong(deskripsi)) {
            throw new IllegalArgumentException("Deskripsi laporan wajib diisi.");
        }
        if (deskripsi.trim().length() > AturanDesa.MAKS_PANJANG_DESKRIPSI) {
            throw new IllegalArgumentException(
                    "Deskripsi maksimal " + AturanDesa.MAKS_PANJANG_DESKRIPSI + " karakter.");
        }
        Pengaduan pengaduan = new Pengaduan(nomorBerikut++, warga, kategori, deskripsi.trim());
        daftarPengaduan.add(pengaduan);
        simpan();
        return pengaduan;
    }

    /**
     * Memeriksa apakah warga boleh menghapus laporan tertentu.
     *
     * @param warga     warga yang ingin menghapus
     * @param pengaduan laporan yang dipilih
     * @throws IllegalArgumentException jika tidak ada laporan yang dipilih
     * @throws IllegalStateException    jika bukan laporan milik warga atau sudah diverifikasi
     */
    public void periksaDapatDihapus(Warga warga, Pengaduan pengaduan) {
        periksaTerpilih(pengaduan);
        if (!pengaduan.getNikPelapor().equals(warga.getNik())) {
            throw new IllegalStateException("Laporan ini bukan milik Anda.");
        }
        if (!Pengaduan.MENUNGGU.equals(pengaduan.getStatus())) {
            throw new IllegalStateException(
                    "Hanya laporan yang masih menunggu verifikasi yang bisa dihapus.");
        }
    }

    /**
     * Menghapus laporan milik warga yang masih menunggu verifikasi.
     *
     * @param warga     pemilik laporan
     * @param pengaduan laporan yang dihapus
     * @throws IllegalArgumentException jika tidak ada laporan yang dipilih
     * @throws IllegalStateException    jika laporan tidak boleh dihapus
     */
    public void hapusPengaduan(Warga warga, Pengaduan pengaduan) {
        periksaDapatDihapus(warga, pengaduan);
        daftarPengaduan.remove(pengaduan);
        simpan();
    }

    // ---------------------------------------------------------------- kepala dusun

    /**
     * Memeriksa apakah kepala dusun boleh memverifikasi laporan tertentu.
     *
     * @param kepalaDusun kepala dusun yang memverifikasi
     * @param pengaduan   laporan yang dipilih
     * @throws IllegalArgumentException jika tidak ada laporan yang dipilih
     * @throws IllegalStateException    jika laporan dari dusun lain atau sudah pernah diverifikasi
     */
    public void periksaDapatDiverifikasi(Kepaladusun kepalaDusun, Pengaduan pengaduan) {
        periksaTerpilih(pengaduan);
        if (!pengaduan.getDusun().equals(kepalaDusun.getDusun())) {
            throw new IllegalStateException("Laporan ini bukan wewenang Anda.");
        }
        if (!Pengaduan.MENUNGGU.equals(pengaduan.getStatus())) {
            throw new IllegalStateException("Laporan ini sudah pernah diverifikasi.");
        }
    }

    /**
     * Menyetujui laporan sehingga diteruskan ke perangkat desa.
     *
     * @param kepalaDusun kepala dusun yang menyetujui
     * @param pengaduan   laporan yang disetujui
     * @throws IllegalArgumentException jika tidak ada laporan yang dipilih
     * @throws IllegalStateException    jika laporan tidak boleh diverifikasi
     */
    public void setujui(Kepaladusun kepalaDusun, Pengaduan pengaduan) {
        periksaDapatDiverifikasi(kepalaDusun, pengaduan);
        pengaduan.setStatus(Pengaduan.DIVERIFIKASI);
        pengaduan.setCatatan("Diverifikasi oleh " + kepalaDusun.getNama());
        simpan();
    }

    /**
     * Menolak laporan beserta alasannya.
     *
     * @param kepalaDusun kepala dusun yang menolak
     * @param pengaduan   laporan yang ditolak
     * @param alasan      alasan penolakan (wajib diisi)
     * @throws IllegalArgumentException jika tidak ada laporan yang dipilih atau alasan kosong
     * @throws IllegalStateException    jika laporan tidak boleh diverifikasi
     */
    public void tolak(Kepaladusun kepalaDusun, Pengaduan pengaduan, String alasan) {
        periksaDapatDiverifikasi(kepalaDusun, pengaduan);
        if (kosong(alasan)) {
            throw new IllegalArgumentException("Alasan penolakan wajib diisi.");
        }
        pengaduan.setStatus(Pengaduan.DITOLAK);
        pengaduan.setCatatan("Ditolak: " + alasan.trim());
        simpan();
    }

    // ---------------------------------------------------------------- perangkat desa

    /**
     * Memperbarui status penanganan laporan yang sudah diverifikasi.
     *
     * @param pengaduan  laporan yang diperbarui
     * @param statusBaru {@link Pengaduan#DITANGANI} atau {@link Pengaduan#SELESAI}
     * @param catatan    keterangan penanganan (wajib diisi)
     * @throws IllegalArgumentException jika tidak ada laporan yang dipilih, status baru tidak valid,
     *                                  atau catatan kosong
     * @throws IllegalStateException    jika laporan belum diverifikasi atau sudah selesai/ditolak
     */
    public void perbaruiStatus(Pengaduan pengaduan, String statusBaru, String catatan) {
        periksaTerpilih(pengaduan);
        if (!dapatDiperbarui(pengaduan)) {
            throw new IllegalStateException(
                    "Hanya laporan yang sudah diverifikasi dan belum selesai yang bisa diperbarui.");
        }
        if (!statusPenanganan(statusBaru)) {
            throw new IllegalArgumentException("Pilih status baru: Sedang Ditangani atau Selesai.");
        }
        if (kosong(catatan)) {
            throw new IllegalArgumentException("Catatan penanganan wajib diisi.");
        }
        pengaduan.setStatus(statusBaru);
        pengaduan.setCatatan(catatan.trim());
        simpan();
    }

    // ---------------------------------------------------------------- pencarian

    /**
     * Mencari laporan milik seorang warga.
     *
     * @param warga        pemilik laporan
     * @param statusFilter filter status (lihat {@link Pengaduan#cocokDenganFilter})
     * @param kataKunci    kata kunci pencarian
     * @return laporan yang cocok
     */
    public List<Pengaduan> cariPengaduanWarga(Warga warga, String statusFilter, String kataKunci) {
        return saring(p -> p.getNikPelapor().equals(warga.getNik()), statusFilter, kataKunci);
    }

    /**
     * Mencari laporan dari dusun seorang kepala dusun.
     *
     * @param kepalaDusun  kepala dusun
     * @param statusFilter filter status
     * @param kataKunci    kata kunci pencarian
     * @return laporan yang cocok
     */
    public List<Pengaduan> cariPengaduanDusun(Kepaladusun kepalaDusun, String statusFilter, String kataKunci) {
        return saring(p -> p.getDusun().equals(kepalaDusun.getDusun()), statusFilter, kataKunci);
    }

    /**
     * Mencari semua laporan (untuk perangkat desa).
     *
     * @param statusFilter filter status
     * @param kataKunci    kata kunci pencarian
     * @return laporan yang cocok
     */
    public List<Pengaduan> cariSemuaPengaduan(String statusFilter, String kataKunci) {
        return saring(p -> true, statusFilter, kataKunci);
    }

    /**
     * Menghitung jumlah laporan untuk setiap status.
     *
     * @return peta status ke jumlah laporan, urut sesuai {@link AturanDesa#DAFTAR_STATUS}
     */
    public Map<String, Long> hitungRekapStatus() {
        Map<String, Long> rekap = new LinkedHashMap<>();
        for (String status : AturanDesa.DAFTAR_STATUS) {
            rekap.put(status, daftarPengaduan.stream().filter(p -> p.getStatus().equals(status)).count());
        }
        return rekap;
    }

    // ---------------------------------------------------------------- helper privat

    private List<Pengaduan> saring(Predicate<Pengaduan> syarat, String statusFilter, String kataKunci) {
        return daftarPengaduan.stream()
                .filter(syarat)
                .filter(p -> p.cocokDenganFilter(statusFilter, kataKunci))
                .collect(Collectors.toList());
    }

    private Optional<Pengguna> cariPengguna(String nik) {
        return daftarPengguna.stream().filter(p -> p.getNik().equals(nik)).findFirst();
    }

    private static boolean kosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }

    private static void periksaTerpilih(Pengaduan pengaduan) {
        if (pengaduan == null) {
            throw new IllegalArgumentException(PESAN_PILIH_LAPORAN);
        }
    }

    private static void periksaFormatNik(String nik) {
        if (!nik.matches("\\d+")) {
            throw new IllegalArgumentException("NIK harus berupa angka.");
        }
        if (nik.length() > AturanDesa.MAKS_PANJANG_NIK) {
            throw new IllegalArgumentException(
                    "NIK maksimal " + AturanDesa.MAKS_PANJANG_NIK + " digit.");
        }
    }

    private static void periksaPanjangPassword(String password) {
        if (password.length() < AturanDesa.MIN_PANJANG_PASSWORD) {
            throw new IllegalArgumentException(
                    "Password minimal " + AturanDesa.MIN_PANJANG_PASSWORD + " karakter.");
        }
    }

    private static boolean dapatDiperbarui(Pengaduan pengaduan) {
        return Pengaduan.DIVERIFIKASI.equals(pengaduan.getStatus())
                || Pengaduan.DITANGANI.equals(pengaduan.getStatus());
    }

    private static boolean statusPenanganan(String status) {
        return Pengaduan.DITANGANI.equals(status) || Pengaduan.SELESAI.equals(status);
    }

    private void simpan() {
        if (penyimpanan == null) {
            return;
        }
        try {
            penyimpanan.simpan(new DataAplikasi(daftarPengguna, daftarPengaduan));
        } catch (IOException e) {
            throw new IllegalStateException("Data tidak dapat disimpan: " + e.getMessage(), e);
        }
    }
}
