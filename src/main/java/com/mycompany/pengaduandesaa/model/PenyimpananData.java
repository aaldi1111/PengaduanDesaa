package com.mycompany.pengaduandesaa.model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/** Menyimpan dan membaca data aplikasi ke file memakai Object Serialization. */
public class PenyimpananData {

    private final Path file;

    /**
     * Menentukan file tujuan penyimpanan.
     *
     * @param namaFile nama atau path file
     */
    public PenyimpananData(String namaFile) {
        this.file = Path.of(namaFile);
    }

    /**
     * Menulis seluruh data ke file (menimpa isi lama).
     *
     * @param data data yang disimpan
     * @throws IOException jika file tidak dapat ditulis
     */
    public void simpan(DataAplikasi data) throws IOException {
        try (ObjectOutputStream keluar = new ObjectOutputStream(Files.newOutputStream(file))) {
            keluar.writeObject(data);
        }
    }

    /**
     * Membaca data dari file.
     *
     * @return data yang tersimpan, atau kosong jika file belum ada
     * @throws IOException jika file ada tetapi tidak dapat dibaca atau formatnya tidak dikenali
     */
    public Optional<DataAplikasi> muat() throws IOException {
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try (ObjectInputStream masuk = new ObjectInputStream(Files.newInputStream(file))) {
            return Optional.of((DataAplikasi) masuk.readObject());
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Format file data tidak dikenali", e);
        }
    }
}
