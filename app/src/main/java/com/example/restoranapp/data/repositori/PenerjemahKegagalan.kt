package com.example.restoranapp.data.repositori

import com.example.restoranapp.data.model.ResponError
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import java.io.IOException
import retrofit2.Response

private const val KODE_BAD_REQUEST = 400
private const val KODE_TIDAK_TERAUTENTIKASI = 401
private const val KODE_TIDAK_DITEMUKAN = 404
private const val KODE_KONFLIK = 409
private const val KODE_MEDIA_TIDAK_DIDUKUNG = 415
private const val KODE_TIDAK_DAPAT_DIPROSES = 422
private const val KODE_KESALAHAN_SERVER = 500

private val pembacaJson = Gson()

/**
 * Menjalankan pemanggilan API dengan aman: respons sukses dibungkus [HasilApi.Berhasil],
 * respons error dan kegagalan koneksi diterjemahkan menjadi [HasilApi.Gagal] berpesan ramah.
 */
suspend fun <T> panggilApiDenganAman(pemanggilan: suspend () -> Response<T>): HasilApi<T> {
    return try {
        val respons = pemanggilan()
        val isiRespons = respons.body()
        if (respons.isSuccessful && isiRespons != null) {
            HasilApi.Berhasil(isiRespons, respons.code())
        } else {
            buatKegagalanDariRespons(respons)
        }
    } catch (kesalahanKoneksi: IOException) {
        HasilApi.Gagal(
            JenisKegagalan.KONEKSI,
            "Koneksi terputus. Periksa jaringan internet, lalu coba lagi."
        )
    }
}

private fun buatKegagalanDariRespons(respons: Response<*>): HasilApi.Gagal {
    val kodeHttp = respons.code()
    val jenis = if (kodeHttp == KODE_TIDAK_TERAUTENTIKASI) {
        JenisKegagalan.AUTENTIKASI
    } else {
        JenisKegagalan.PERMINTAAN_DITOLAK
    }
    return HasilApi.Gagal(jenis, terjemahkanKodeHttp(kodeHttp, bacaPesanServer(respons)))
}

private fun terjemahkanKodeHttp(kodeHttp: Int, pesanServer: String?): String = when (kodeHttp) {
    KODE_BAD_REQUEST -> "Format permintaan tidak sesuai. Periksa data yang dikirim."
    KODE_TIDAK_TERAUTENTIKASI -> "Username atau kata sandi salah."
    KODE_TIDAK_DITEMUKAN -> "Data tidak ditemukan. Periksa ID pesanan atau alamat API."
    KODE_KONFLIK -> "Permintaan bentrok. Periksa urutan perubahan status atau kunci pesanan yang dipakai ulang."
    KODE_MEDIA_TIDAK_DIDUKUNG -> "Jenis konten tidak didukung server (Content-Type harus application/json)."
    KODE_TIDAK_DAPAT_DIPROSES -> pesanServer ?: "Data tidak valid. Periksa nomor meja, porsi, kode makanan, atau status."
    KODE_KESALAHAN_SERVER -> "Server sedang bermasalah. Coba lagi beberapa saat lagi."
    else -> "Terjadi kesalahan tak terduga (kode $kodeHttp)."
}

/** Membaca field "pesan" dari body error. Mengembalikan null bila body kosong atau bukan JSON. */
private fun bacaPesanServer(respons: Response<*>): String? {
    val isiError = respons.errorBody()?.string().orEmpty()
    if (isiError.isBlank()) return null
    return try {
        pembacaJson.fromJson(isiError, ResponError::class.java)?.pesan
    } catch (formatTidakValid: JsonSyntaxException) {
        null
    }
}
