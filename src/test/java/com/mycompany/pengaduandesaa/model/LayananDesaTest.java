package com.mycompany.pengaduandesaa.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;

/**
 * Pengujian logika bisnis {@link LayananDesa}.
 * Setiap tes memakai pola Arrange-Act-Assert dan mencakup skenario normal,
 * kasus batas, serta exception.
 */
class LayananDesaTest {

    private LayananDesa layanan;
    private Warga budi;
    private Warga cecep;
    private Kepaladusun asep;
    private Kepaladusun yanto;
    private Perangkatdesa sukri;

    @BeforeEach
    void siapkan() {
        layanan = new LayananDesa();
        budi = new Warga("111", "Budi", "1111", "Pahlawan");
        cecep = new Warga("112", "Cecep", "1112", "Kedaton");
        asep = new Kepaladusun("121", "Pak Asep", "1211", "Pahlawan");
        yanto = new Kepaladusun("122", "Pak Yanto", "1222", "Kedaton");
        sukri = new Perangkatdesa("1991", "Pak Sukri", "1999", "Sekretaris Desa");
        for (Pengguna p : List.of(budi, cecep, asep, yanto, sukri)) {
            layanan.tambahPengguna(p);
        }
    }

    // ------------------------------------------------------------ login

    @Test
    void loginBerhasilDenganNikDanPasswordBenar() {
        assertSame(budi, layanan.login("111", "1111"));
        assertSame(asep, layanan.login("121", "1211"));
    }

    @Test
    void loginMengabaikanSpasiDiAwalDanAkhirNik() {
        assertSame(budi, layanan.login("  111  ", "1111"));
    }

    @Test
    void loginPasswordSalahMelemparException() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> layanan.login("111", "salah"));
        assertEquals("NIK atau password salah.", e.getMessage());
    }

    @Test
    void loginNikTidakTerdaftarMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> layanan.login("999", "1111"));
    }

    @Test
    void loginKolomKosongAtauNullMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> layanan.login("", "1111"));
        assertThrows(IllegalArgumentException.class, () -> layanan.login("111", "   "));
        assertThrows(IllegalArgumentException.class, () -> layanan.login(null, null));
    }

    // ------------------------------------------------------------ daftar warga

    @Test
    void daftarWargaBaruBerhasilDanBisaLogin() {
        Warga dewi = layanan.daftarWarga("113", " Dewi ", "9999", "Kedaton");

        assertEquals("Dewi", dewi.getNama());
        assertSame(dewi, layanan.login("113", "9999"));
    }

    @Test
    void daftarWargaNikBukanAngkaMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> layanan.daftarWarga("abc", "Dewi", "9999", "Kedaton"));
        assertThrows(IllegalArgumentException.class, () -> layanan.daftarWarga("-12", "Dewi", "9999", "Kedaton"));
    }

    @Test
    void daftarWargaBatasPanjangNik() {
        String nikPasStandar = "1".repeat(AturanDesa.MAKS_PANJANG_NIK);
        String nikTerlaluPanjang = "1".repeat(AturanDesa.MAKS_PANJANG_NIK + 1);

        assertEquals(nikPasStandar, layanan.daftarWarga(nikPasStandar, "Dewi", "9999", "Kedaton").getNik());
        assertThrows(IllegalArgumentException.class,
                () -> layanan.daftarWarga(nikTerlaluPanjang, "Dewi", "9999", "Kedaton"));
    }

    @Test
    void daftarWargaNikGandaMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> layanan.daftarWarga("111", "Dewi", "9999", "Kedaton"));
    }

    @Test
    void daftarWargaBatasPanjangPassword() {
        String passwordPas = "x".repeat(AturanDesa.MIN_PANJANG_PASSWORD);
        String passwordKurang = "x".repeat(AturanDesa.MIN_PANJANG_PASSWORD - 1);

        assertEquals("113", layanan.daftarWarga("113", "Dewi", passwordPas, "Kedaton").getNik());
        assertThrows(IllegalArgumentException.class, () -> layanan.daftarWarga("114", "Eko", passwordKurang, "Kedaton"));
    }

    @Test
    void daftarWargaKolomKosongAtauDusunTidakDikenalMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> layanan.daftarWarga("113", "", "9999", "Kedaton"));
        assertThrows(IllegalArgumentException.class, () -> layanan.daftarWarga("113", "Dewi", "9999", null));
        assertThrows(IllegalArgumentException.class, () -> layanan.daftarWarga("113", "Dewi", "9999", "Antah Berantah"));
    }

    // ------------------------------------------------------------ ganti password

    @Test
    void gantiPasswordBerhasil() {
        layanan.gantiPassword(budi, "1111", "2222", "2222");

        assertTrue(budi.cekPassword("2222"));
        assertFalse(budi.cekPassword("1111"));
    }

    @Test
    void gantiPasswordGagalUntukInputTidakValid() {
        assertThrows(IllegalArgumentException.class, () -> layanan.gantiPassword(budi, "salah", "2222", "2222"));
        assertThrows(IllegalArgumentException.class, () -> layanan.gantiPassword(budi, "1111", "2222", "3333"));
        assertThrows(IllegalArgumentException.class, () -> layanan.gantiPassword(budi, "1111", "123", "123"));
        assertThrows(IllegalArgumentException.class, () -> layanan.gantiPassword(budi, "", "2222", "2222"));
        assertTrue(budi.cekPassword("1111"));
    }

    // ------------------------------------------------------------ kirim laporan

    @Test
    void kirimPengaduanBerhasilBerstatusMenunggu() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Infrastruktur", "  Jalan berlubang  ");

        assertEquals(1, p.getId());
        assertEquals("Jalan berlubang", p.getDeskripsi());
        assertEquals(Pengaduan.MENUNGGU, p.getStatus());
        assertEquals("Pahlawan", p.getDusun());
    }

    @Test
    void nomorLaporanBertambahBerurutan() {
        Pengaduan pertama = layanan.kirimPengaduan(budi, "Kebersihan", "Sampah");
        Pengaduan kedua = layanan.kirimPengaduan(cecep, "Keamanan", "Lampu mati");

        assertEquals(1, pertama.getId());
        assertEquals(2, kedua.getId());
    }

    @Test
    void kirimPengaduanKategoriAtauDeskripsiTidakValidMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> layanan.kirimPengaduan(budi, null, "Isi"));
        assertThrows(IllegalArgumentException.class, () -> layanan.kirimPengaduan(budi, "Lainnya", "Isi"));
        assertThrows(IllegalArgumentException.class, () -> layanan.kirimPengaduan(budi, "Kebersihan", "   "));
    }

    @Test
    void kirimPengaduanBatasPanjangDeskripsi() {
        String pas = "a".repeat(AturanDesa.MAKS_PANJANG_DESKRIPSI);
        String kelebihan = "a".repeat(AturanDesa.MAKS_PANJANG_DESKRIPSI + 1);

        assertEquals(AturanDesa.MAKS_PANJANG_DESKRIPSI,
                layanan.kirimPengaduan(budi, "Kebersihan", pas).getDeskripsi().length());
        assertThrows(IllegalArgumentException.class, () -> layanan.kirimPengaduan(budi, "Kebersihan", kelebihan));
    }

    // ------------------------------------------------------------ hapus laporan

    @Test
    void wargaBisaMenghapusLaporanYangMasihMenunggu() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Kebersihan", "Sampah");

        layanan.hapusPengaduan(budi, p);

        assertTrue(layanan.cariPengaduanWarga(budi, null, null).isEmpty());
    }

    @Test
    void laporanYangSudahDiverifikasiTidakBisaDihapus() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Kebersihan", "Sampah");
        layanan.setujui(asep, p);

        assertThrows(IllegalStateException.class, () -> layanan.hapusPengaduan(budi, p));
        assertEquals(1, layanan.cariPengaduanWarga(budi, null, null).size());
    }

    @Test
    void wargaTidakBisaMenghapusLaporanMilikOrangLain() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Kebersihan", "Sampah");

        assertThrows(IllegalStateException.class, () -> layanan.hapusPengaduan(cecep, p));
    }

    @Test
    void hapusTanpaMemilihLaporanMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> layanan.hapusPengaduan(budi, null));
    }

    // ------------------------------------------------------------ verifikasi

    @Test
    void kepalaDusunBisaMenyetujuiLaporanDusunnya() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Infrastruktur", "Jalan rusak");

        layanan.setujui(asep, p);

        assertEquals(Pengaduan.DIVERIFIKASI, p.getStatus());
        assertEquals("Diverifikasi oleh Pak Asep", p.getCatatan());
    }

    @Test
    void kepalaDusunLainTidakBerwenangMemverifikasi() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Infrastruktur", "Jalan rusak");

        assertThrows(IllegalStateException.class, () -> layanan.setujui(yanto, p));
        assertEquals(Pengaduan.MENUNGGU, p.getStatus());
    }

    @Test
    void laporanTidakBisaDiverifikasiDuaKali() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Infrastruktur", "Jalan rusak");
        layanan.setujui(asep, p);

        assertThrows(IllegalStateException.class, () -> layanan.setujui(asep, p));
        assertThrows(IllegalStateException.class, () -> layanan.tolak(asep, p, "Alasan"));
    }

    @Test
    void tolakLaporanMenyimpanAlasan() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Keamanan", "Laporan tidak jelas");

        layanan.tolak(asep, p, "  Foto tidak jelas  ");

        assertEquals(Pengaduan.DITOLAK, p.getStatus());
        assertEquals("Ditolak: Foto tidak jelas", p.getCatatan());
    }

    @Test
    void tolakTanpaAlasanMelemparExceptionDanStatusTidakBerubah() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Keamanan", "Laporan");

        assertThrows(IllegalArgumentException.class, () -> layanan.tolak(asep, p, "  "));
        assertEquals(Pengaduan.MENUNGGU, p.getStatus());
    }

    @Test
    void verifikasiTanpaMemilihLaporanMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> layanan.setujui(asep, null));
    }

    // ------------------------------------------------------------ penanganan

    @Test
    void perangkatDesaBisaMenanganiLaluMenyelesaikanLaporanTerverifikasi() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Infrastruktur", "Jalan rusak");
        layanan.setujui(asep, p);

        layanan.perbaruiStatus(p, Pengaduan.DITANGANI, "Survei lokasi");
        assertEquals(Pengaduan.DITANGANI, p.getStatus());

        layanan.perbaruiStatus(p, Pengaduan.SELESAI, "Sudah ditambal");
        assertEquals(Pengaduan.SELESAI, p.getStatus());
        assertEquals("Sudah ditambal", p.getCatatan());
    }

    @Test
    void laporanBelumDiverifikasiDanSudahSelesaiTidakBisaDiperbarui() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Infrastruktur", "Jalan rusak");

        assertThrows(IllegalStateException.class, () -> layanan.perbaruiStatus(p, Pengaduan.SELESAI, "Catatan"));

        layanan.setujui(asep, p);
        layanan.perbaruiStatus(p, Pengaduan.SELESAI, "Beres");
        assertThrows(IllegalStateException.class, () -> layanan.perbaruiStatus(p, Pengaduan.DITANGANI, "Lagi"));
    }

    @Test
    void laporanDitolakTidakBisaDiperbarui() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Infrastruktur", "Jalan rusak");
        layanan.tolak(asep, p, "Tidak valid");

        assertThrows(IllegalStateException.class, () -> layanan.perbaruiStatus(p, Pengaduan.SELESAI, "Catatan"));
    }

    @Test
    void perbaruiStatusDenganInputTidakValidMelemparException() {
        Pengaduan p = layanan.kirimPengaduan(budi, "Infrastruktur", "Jalan rusak");
        layanan.setujui(asep, p);

        assertThrows(IllegalArgumentException.class, () -> layanan.perbaruiStatus(p, Pengaduan.DITOLAK, "Catatan"));
        assertThrows(IllegalArgumentException.class, () -> layanan.perbaruiStatus(p, null, "Catatan"));
        assertThrows(IllegalArgumentException.class, () -> layanan.perbaruiStatus(p, Pengaduan.SELESAI, ""));
        assertThrows(IllegalArgumentException.class, () -> layanan.perbaruiStatus(null, Pengaduan.SELESAI, "Catatan"));
    }

    // ------------------------------------------------------------ pencarian dan rekap

    @Test
    void kepalaDusunHanyaMelihatLaporanDusunnya() {
        layanan.kirimPengaduan(budi, "Kebersihan", "Sampah di Pahlawan");
        layanan.kirimPengaduan(cecep, "Kebersihan", "Sampah di Kedaton");

        List<Pengaduan> untukAsep = layanan.cariPengaduanDusun(asep, null, null);
        List<Pengaduan> untukYanto = layanan.cariPengaduanDusun(yanto, null, null);

        assertEquals(1, untukAsep.size());
        assertEquals("Pahlawan", untukAsep.get(0).getDusun());
        assertEquals(1, untukYanto.size());
    }

    @Test
    void perangkatDesaMelihatSemuaLaporanDenganFilter() {
        Pengaduan p1 = layanan.kirimPengaduan(budi, "Infrastruktur", "Jalan berlubang");
        layanan.kirimPengaduan(cecep, "Kebersihan", "Sampah menumpuk");
        layanan.setujui(asep, p1);

        assertEquals(2, layanan.cariSemuaPengaduan(AturanDesa.SEMUA_STATUS, "").size());
        assertEquals(1, layanan.cariSemuaPengaduan(Pengaduan.DIVERIFIKASI, "").size());
        assertEquals(1, layanan.cariSemuaPengaduan(null, "sampah").size());
        assertTrue(layanan.cariSemuaPengaduan(null, "tidak ada").isEmpty());
    }

    @Test
    void rekapStatusMenghitungSetiapStatusSesuaiUrutan() {
        Pengaduan p1 = layanan.kirimPengaduan(budi, "Infrastruktur", "A");
        Pengaduan p2 = layanan.kirimPengaduan(budi, "Kebersihan", "B");
        layanan.kirimPengaduan(cecep, "Keamanan", "C");
        layanan.setujui(asep, p1);
        layanan.tolak(asep, p2, "Alasan");

        Map<String, Long> rekap = layanan.hitungRekapStatus();

        assertEquals(AturanDesa.DAFTAR_STATUS, List.copyOf(rekap.keySet()));
        assertEquals(1L, rekap.get(Pengaduan.MENUNGGU));
        assertEquals(1L, rekap.get(Pengaduan.DIVERIFIKASI));
        assertEquals(1L, rekap.get(Pengaduan.DITOLAK));
        assertEquals(0L, rekap.get(Pengaduan.SELESAI));
    }

    // ------------------------------------------------------------ penyimpanan

    @Test
    void dataTersimpanDanTermuatKembaliOlehLayananBaru(@TempDir Path folder) {
        String file = folder.resolve("data.dat").toString();
        LayananDesa pertama = new LayananDesa(new PenyimpananData(file));
        pertama.muatAtauIsiDataAwal();
        Warga wargaAwal = (Warga) pertama.login("111", "1111");
        Pengaduan p = pertama.kirimPengaduan(wargaAwal, "Infrastruktur", "Jalan rusak");
        pertama.setujui((Kepaladusun) pertama.login("121", "1211"), p);
        pertama.gantiPassword(wargaAwal, "1111", "2222", "2222");

        LayananDesa kedua = new LayananDesa(new PenyimpananData(file));
        kedua.muatAtauIsiDataAwal();

        Warga wargaDimuat = (Warga) kedua.login("111", "2222");
        List<Pengaduan> laporan = kedua.cariPengaduanWarga(wargaDimuat, null, null);
        assertEquals(1, laporan.size());
        assertEquals(Pengaduan.DIVERIFIKASI, laporan.get(0).getStatus());
        // nomor laporan berikutnya melanjutkan, bukan mulai dari 1 lagi
        assertEquals(2, kedua.kirimPengaduan(wargaDimuat, "Keamanan", "Lampu mati").getId());
    }

    @Test
    void layananTanpaFileMengisiDataAwalSaatDimuat() {
        LayananDesa baru = new LayananDesa();
        baru.muatAtauIsiDataAwal();

        assertEquals("Budi", baru.login("111", "1111").getNama());
        assertEquals("Pak Sukri", baru.login("1991", "1999").getNama());
    }
}
