package com.mycompany.pengaduandesaa.view;

/**
 * Isian dialog ganti password.
 *
 * @param lama   password lama
 * @param baru   password baru
 * @param ulangi pengulangan password baru
 */
public record InputGantiPassword(String lama, String baru, String ulangi) { }
