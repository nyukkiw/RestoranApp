# RestoranApp

Aplikasi Android untuk pelayan restoran: melihat menu, mencatat pesanan meja, melihat riwayat, mengubah status pesanan, dan menampilkan statistik harian. Aplikasi mengambil dan mengirim data lewat REST API restoran milik dosen. Tugas akhir Pemrograman Android (Kotlin, tampilan XML).

## Status fitur

| Fitur | Status |
|---|---|
| Layar masuk | Selesai |
| Menu | Selesai |
| Pesanan baru (validasi, kunci idempotensi, kirim ulang) | Selesai |
| Riwayat dan detail pesanan | Dalam pengerjaan |
| Ubah status pesanan | Dalam pengerjaan |
| Statistik harian | Dalam pengerjaan |

## Cara menjalankan

1. Buka folder proyek ini di **Android Studio**.
2. Tunggu **Gradle sync** selesai. Android Studio memakai JDK bawaannya sendiri, jadi tidak perlu mengatur Java.
3. Pilih emulator atau HP Android (minimal Android 7.0 / API 24), lalu tekan **Run**.
4. Di layar masuk, isi username dan kata sandi, lalu tekan **Masuk**.

### Akun uji
Server restoran dosen saat ini **tidak memeriksa username dan kata sandi**, jadi isian apa pun diterima (misalnya `uji` dan `uji`). Jika dosen menyediakan akun uji, masukkan akun itu di layar masuk. Akun hanya disimpan di memori selama aplikasi berjalan. Tidak ada akun yang ditulis di kode, repositori, atau log.

## Alamat API

Alamat dasar ada di satu tempat, yaitu `app/build.gradle.kts`:

```kotlin
buildConfigField("String", "BASE_URL", "\"http://203.194.114.244/api_restoran/\"")
```

Gradle menyalinnya ke `BuildConfig.BASE_URL`, lalu `KlienRestoran.kt` memakainya. Daftar endpoint (`menu.php`, `pesanan.php`) ada di `LayananRestoran.kt`. Untuk mengganti server, ubah baris di atas lalu jalankan Gradle sync. Alamat harus diakhiri `/`.

HTTP tanpa enkripsi hanya diizinkan pada build **debug** dan hanya untuk host `203.194.114.244` (`app/src/debug/res/xml/konfigurasi_keamanan_jaringan.xml`).

## Memasang APK debug

1. Bangun APK: menu **Build > Build APK(s)**, atau jalankan `gradlew assembleDebug`.
2. Berkas hasilnya ada di `app/build/outputs/apk/debug/app-debug.apk`.
3. Salin ke HP, lalu aktifkan izin **pasang dari sumber tidak dikenal** untuk aplikasi yang dipakai membuka berkas (pengelola berkas, WhatsApp, atau Drive).
4. Buka berkas APK dan pasang.

Gunakan APK **debug**. Berkas `*-unsigned.apk` tidak bisa dipasang.

## Catatan data uji

- Pesanan yang sudah tercatat **tidak bisa dihapus** (server hanya mendukung GET, POST, dan PATCH). Pesanan baru hanya bisa dibatalkan selama statusnya `baru`.
- Server dipakai bersama, jadi gunakan nomor meja uji (misalnya 99) dan batasi jumlah pesanan.
- Aturan status: `baru` menjadi `diproses` atau `dibatalkan`, `diproses` menjadi `selesai`. Status `selesai` dan `dibatalkan` sudah final.

## Struktur kode

```
app/src/main/java/com/example/restoranapp/
  data/
    model/        model data JSON dan aturan status
    jaringan/     Retrofit, Basic Auth, penyimpan akun
    repositori/   pemanggil API dan penerjemah error ke pesan ramah
  ui/
    masuk/        layar masuk
    utama/        halaman utama dengan navigasi bawah
    menu/         layar Menu
    pesananbaru/  layar Pesanan baru dan validator
    riwayat/      layar Riwayat
    statistik/    layar Statistik
  util/           pemformat rupiah
```

## Menjalankan unit test

```
gradlew testDebugUnitTest
```

Dengan JDK 11 atau lebih baru. Tes yang ada saat ini memeriksa validasi pesanan (nomor meja dan porsi 1 sampai 999, penggabungan kode makanan yang sama).
