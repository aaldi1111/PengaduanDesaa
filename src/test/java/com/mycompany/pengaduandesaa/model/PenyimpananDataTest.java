package com.mycompany.pengaduandesaa.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pengujian penyimpanan data dengan serialization. */
class PenyimpananDataTest {

    @TempDir
    Path folderSementara;

    @Test
    void fileBelumAdaMenghasilkanOptionalKosong() throws IOException {
        PenyimpananData penyimpanan = new PenyimpananData(folderSementara.resolve("belum_ada.dat").toString());

        assertTrue(penyimpanan.muat().isEmpty());
    }

    @Test
    void dataYangDisimpanBisaDibacaKembaliUtuh() throws IOException {
        PenyimpananData penyimpanan = new PenyimpananData(folderSementara.resolve("data.dat").toString());
        Warga budi = new Warga("111", "Budi", "1111", "Pahlawan");
        Pengaduan laporan = new Pengaduan(3, budi, "Kebersihan", "Sampah menumpuk");
        laporan.setStatus(Pengaduan.SELESAI);
        laporan.setCatatan("Sudah diangkut");

        penyimpanan.simpan(new DataAplikasi(List.of(budi), List.of(laporan)));
        Optional<DataAplikasi> hasil = penyimpanan.muat();

        assertTrue(hasil.isPresent());
        assertEquals(1, hasil.get().getDaftarPengguna().size());
        assertTrue(hasil.get().getDaftarPengguna().get(0).cekPassword("1111"));
        Pengaduan dibaca = hasil.get().getDaftarPengaduan().get(0);
        assertEquals(3, dibaca.getId());
        assertEquals(Pengaduan.SELESAI, dibaca.getStatus());
        assertEquals("Sudah diangkut", dibaca.getCatatan());
    }

    @Test
    void fileRusakMelemparIOException() throws IOException {
        Path rusak = folderSementara.resolve("rusak.dat");
        Files.write(rusak, "bukan data serialization".getBytes(StandardCharsets.UTF_8));
        PenyimpananData penyimpanan = new PenyimpananData(rusak.toString());

        assertThrows(IOException.class, penyimpanan::muat);
    }
}
