package com.mycompany.pengaduandesaa.controller;

import com.mycompany.pengaduandesaa.view.DialogUi;
import javafx.scene.control.Alert;

/**
 * Menjalankan aksi dengan penanganan eksepsi yang seragam.
 * Pelanggaran aturan dari lapisan Model ditampilkan sebagai pop-up peringatan,
 * sehingga aplikasi tidak crash dan setiap Controller tidak perlu menulis try-catch sendiri.
 */
final class EksekusiAman {

    private static final String JUDUL_PERINGATAN = "Tidak dapat diproses";

    private EksekusiAman() {
        // class utilitas, tidak untuk dibuat objeknya
    }

    /**
     * Menjalankan aksi dan menampilkan pesan jika Model menolaknya.
     *
     * @param aksi aksi yang dijalankan
     */
    static void jalankan(Runnable aksi) {
        try {
            aksi.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            DialogUi.tampilkanPesan(Alert.AlertType.WARNING, JUDUL_PERINGATAN, e.getMessage());
        }
    }
}
