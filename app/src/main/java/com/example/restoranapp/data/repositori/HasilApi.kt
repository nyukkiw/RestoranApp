package com.example.restoranapp.data.repositori

/** Hasil sebuah pemanggilan API: berhasil membawa data, gagal membawa pesan yang siap ditampilkan. */
sealed interface HasilApi<out T> {

    /** [kodeHttp] disimpan karena 201 (pesanan baru) dan 200 (pengiriman ulang) harus dibedakan. */
    data class Berhasil<T>(val data: T, val kodeHttp: Int) : HasilApi<T>

    data class Gagal(val jenis: JenisKegagalan, val pesan: String) : HasilApi<Nothing>
}

enum class JenisKegagalan {
    /** Koneksi terputus atau waktu habis. Layar sebaiknya menawarkan tombol coba lagi. */
    KONEKSI,

    /** Username atau kata sandi ditolak server (401). */
    AUTENTIKASI,

    /** Server menolak permintaan karena alasan lain (400, 404, 409, 415, 422, 500, dan seterusnya). */
    PERMINTAAN_DITOLAK
}
