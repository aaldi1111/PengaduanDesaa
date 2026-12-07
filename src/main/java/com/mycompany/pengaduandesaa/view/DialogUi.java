package com.mycompany.pengaduandesaa.view;

import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.GridPane;

/** Kumpulan pop-up (Alert dan dialog) yang dipakai aplikasi. Hanya menampilkan dan menerima isian. */
public final class DialogUi {

    private DialogUi() {
        // class utilitas, tidak untuk dibuat objeknya
    }

    /**
     * Menampilkan pop-up pesan dan menunggu pengguna menutupnya.
     *
     * @param tipe  jenis pop-up (informasi, peringatan, kesalahan)
     * @param judul judul jendela
     * @param pesan isi pesan
     */
    public static void tampilkanPesan(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    /**
     * Meminta alasan penolakan laporan.
     *
     * @param idLaporan nomor laporan yang ditolak
     * @return alasan yang diketik, atau kosong jika dialog dibatalkan
     */
    public static Optional<String> mintaAlasanPenolakan(int idLaporan) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Tolak Laporan");
        dialog.setHeaderText("Laporan #" + idLaporan);
        dialog.setContentText("Alasan penolakan:");
        return dialog.showAndWait();
    }

    /**
     * Meminta konfirmasi penghapusan laporan.
     *
     * @param idLaporan nomor laporan yang akan dihapus
     * @return true jika pengguna menekan OK
     */
    public static boolean konfirmasiHapus(int idLaporan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Hapus laporan");
        alert.setHeaderText(null);
        alert.setContentText("Hapus laporan #" + idLaporan + "?");
        Optional<ButtonType> jawaban = alert.showAndWait();
        return jawaban.isPresent() && jawaban.get() == ButtonType.OK;
    }

    /**
     * Menampilkan dialog ganti password.
     *
     * @return isian pengguna, atau kosong jika dialog dibatalkan
     */
    public static Optional<InputGantiPassword> mintaGantiPassword() {
        PasswordField pfLama = new PasswordField();
        PasswordField pfBaru = new PasswordField();
        PasswordField pfUlangi = new PasswordField();

        GridPane isi = new GridPane();
        isi.setHgap(GayaUi.JARAK_KECIL);
        isi.setVgap(GayaUi.JARAK_KECIL);
        isi.setPadding(new Insets(GayaUi.PADDING));
        isi.add(new Label("Password lama"), 0, 0);
        isi.add(pfLama, 1, 0);
        isi.add(new Label("Password baru"), 0, 1);
        isi.add(pfBaru, 1, 1);
        isi.add(new Label("Ulangi password baru"), 0, 2);
        isi.add(pfUlangi, 1, 2);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Ganti Password");
        dialog.getDialogPane().setContent(isi);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> jawaban = dialog.showAndWait();
        if (jawaban.isEmpty() || jawaban.get() != ButtonType.OK) {
            return Optional.empty();
        }
        return Optional.of(new InputGantiPassword(pfLama.getText(), pfBaru.getText(), pfUlangi.getText()));
    }
}
