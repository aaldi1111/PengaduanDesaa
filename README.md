# Sistem Informasi Pengaduan dan Aspirasi Masyarakat Desa dengan Verifikasi Kepala Dusun

Aplikasi desktop berbasis **Java + JavaFX** (arsitektur **MVC**) untuk project akhir mata kuliah
Pemrograman Berorientasi Objek, S1 Sistem Informasi, Universitas Lampung.

## Deskripsi
Warga desa sering menyampaikan pengaduan secara lisan sehingga tidak tercatat dan tidak jelas tindak lanjutnya.
Aplikasi ini mencatat pengaduan atau aspirasi warga, lalu menyaringnya lewat **verifikasi Kepala Dusun** sebelum
diteruskan ke perangkat desa. Warga dapat memantau status laporannya.

Alur laporan:

Warga lapor -> Kepala Dusun verifikasi (setujui / tolak + alasan) -> Perangkat Desa tangani -> Selesai


Status laporan: `Menunggu Verifikasi`, `Diverifikasi`, `Ditolak`, `Sedang Ditangani`, `Selesai`.

## Fitur
- Login tiga peran (warga, Kepala Dusun, perangkat desa) dan pendaftaran warga baru
- Warga: kirim laporan, lihat riwayat dan status, hapus laporan yang masih menunggu verifikasi
- Kepala Dusun: setujui atau tolak (wajib alasan) laporan dari dusunnya saja
- Perangkat desa: lihat semua laporan, ubah status menjadi *Sedang Ditangani* atau *Selesai* disertai catatan, rekap per status


## Struktur MVC
```
src/main/java/com/mycompany/pengaduandesaa/
├── App.java                      titik masuk: merangkai Model, View, Controller
├── model/                        MODEL: data dan logika bisnis (tanpa JavaFX)
│   ├── Pengguna.java             superclass abstrak (nik, nama, password, dusun)
│   ├── Warga.java                subclass Pengguna
│   ├── Kepaladusun.java          subclass Pengguna
│   ├── Perangkatdesa.java        subclass Pengguna
│   ├── Pengaduan.java            data laporan + logika filter
│   ├── LayananDesa.java          SEMUA aturan bisnis: validasi, wewenang, perpindahan status
│   ├── AturanDesa.java           konstanta aturan (tanpa magic number)
│   ├── DataAplikasi.java         pembungkus data untuk disimpan
│   └── PenyimpananData.java      baca/tulis file (serialization)
├── view/                         VIEW: tampilan JavaFX saja, tanpa logika bisnis
│   ├── LoginView, DaftarView
│   ├── DashboardView             kerangka dashboard (bar atas, filter, tabel)
│   ├── DashboardWargaView, DashboardKepalaDusunView, DashboardPerangkatView
│   └── DialogUi, InputGantiPassword, GayaUi
└── controller/                   CONTROLLER: menghubungkan View dan Model
    ├── NavigasiAplikasi          perpindahan halaman
    ├── LoginController, DaftarController
    ├── DashboardController       perilaku bersama semua dashboard
    ├── WargaController, KepalaDusunController, PerangkatController
    └── EksekusiAman              try-catch seragam untuk semua aksi

src/test/java/com/mycompany/pengaduandesaa/model/   unit test JUnit 5
```

Pembagian tanggung jawab:
- **Model** menyimpan data dan memegang semua aturan. Pelanggaran aturan dilaporkan lewat
  `IllegalArgumentException` (input tidak valid) atau `IllegalStateException` (aksi tidak diizinkan).
- **View** hanya membuat tampilan, menyediakan getter isian, dan menerima aksi lewat `setAksiXxx(Runnable)`.
- **Controller** memasang aksi pada View, memanggil Model, menangkap eksepsinya, lalu memperbarui View.


## Cara menjalankan pengujian
Unit test memakai **JUnit 5** dan menguji Model (login, pendaftaran, kirim laporan, verifikasi, penanganan,
hapus laporan, ganti password, filter, rekap, dan penyimpanan file): skenario normal, kasus batas, dan exception.

