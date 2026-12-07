package com.mycompany.pengaduandesaa.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Pengujian class Pengguna dan subclass-nya (inheritance dan polymorphism). */
class PenggunaTest {

    @Test
    void getPeranMengikutiJenisPengguna() {
        Pengguna warga = new Warga("1", "Budi", "1111", "Pahlawan");
        Pengguna kepalaDusun = new Kepaladusun("2", "Asep", "1211", "Pahlawan");
        Pengguna perangkat = new Perangkatdesa("3", "Sukri", "1999", "Sekretaris Desa");

        assertEquals("Warga", warga.getPeran());
        assertEquals("Kepala Dusun", kepalaDusun.getPeran());
        assertEquals("Perangkat Desa (Sekretaris Desa)", perangkat.getPeran());
    }

    @Test
    void cekPasswordHanyaBenarUntukPasswordYangSama() {
        Pengguna warga = new Warga("1", "Budi", "1111", "Pahlawan");

        assertTrue(warga.cekPassword("1111"));
        assertFalse(warga.cekPassword("1112"));
        assertFalse(warga.cekPassword(""));
    }

    @Test
    void perangkatDesaTidakTerikatDusun() {
        Pengguna perangkat = new Perangkatdesa("3", "Sukri", "1999", "Sekretaris Desa");

        assertEquals(Pengguna.TANPA_DUSUN, perangkat.getDusun());
    }

    @Test
    void setPasswordMengubahPasswordYangBerlaku() {
        Pengguna warga = new Warga("1", "Budi", "1111", "Pahlawan");

        warga.setPassword("2222");

        assertTrue(warga.cekPassword("2222"));
        assertFalse(warga.cekPassword("1111"));
    }
}
