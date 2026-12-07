package com.mycompany.pengaduandesaa.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pengujian class Pengaduan, termasuk logika filter status dan kata kunci. */
class PengaduanTest {

    private Pengaduan pengaduan;

    @BeforeEach
    void siapkan() {
        Warga budi = new Warga("111", "Budi", "1111", "Pahlawan");
        pengaduan = new Pengaduan(7, budi, "Infrastruktur", "Jalan berlubang depan balai");
    }

    @Test
    void laporanBaruBerstatusMenunggu() {
        assertEquals(7, pengaduan.getId());
        assertEquals("111", pengaduan.getNikPelapor());
        assertEquals("Pahlawan", pengaduan.getDusun());
        assertEquals(Pengaduan.MENUNGGU, pengaduan.getStatus());
        assertEquals("-", pengaduan.getCatatan());
    }

    @Test
    void filterSemuaStatusDanKataKosongSelaluCocok() {
        assertTrue(pengaduan.cocokDenganFilter(AturanDesa.SEMUA_STATUS, ""));
        assertTrue(pengaduan.cocokDenganFilter(null, null));
    }

    @Test
    void filterStatusHanyaCocokDenganStatusSama() {
        assertTrue(pengaduan.cocokDenganFilter(Pengaduan.MENUNGGU, ""));
        assertFalse(pengaduan.cocokDenganFilter(Pengaduan.SELESAI, ""));
    }

    @Test
    void kataKunciTidakPeduliHurufBesarKecilDanMencariDiKategori() {
        assertTrue(pengaduan.cocokDenganFilter(null, "BERLUBANG"));
        assertTrue(pengaduan.cocokDenganFilter(null, "infrastruktur"));
        assertTrue(pengaduan.cocokDenganFilter(null, "  balai  "));
        assertFalse(pengaduan.cocokDenganFilter(null, "sampah"));
    }
}
