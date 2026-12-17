package com.example.restoranapp.data.repositori

import com.example.restoranapp.data.jaringan.KlienRestoran
import com.example.restoranapp.data.jaringan.LayananRestoran
import com.example.restoranapp.data.model.PermintaanPesananBaru
import com.example.restoranapp.data.model.PermintaanUbahStatus
import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.data.model.ResponDaftarPesanan
import com.example.restoranapp.data.model.ResponPesanan
import com.example.restoranapp.data.model.StatusPesanan
import retrofit2.Response

class RepositoriPesanan(
    private val layanan: LayananRestoran = KlienRestoran.layananRestoran
) {

    /**
     * Kirim pesanan baru. Pakai ulang [kunciIdempotensi] dan isi yang sama bila hasil pengiriman
     * belum diketahui (koneksi putus). Server membalas 201 untuk pesanan baru, 200 untuk kiriman ulang.
     */
    suspend fun kirimPesananBaru(
        kunciIdempotensi: String,
        permintaan: PermintaanPesananBaru
    ): HasilApi<Pesanan> = ambilPesananDariRespon {
        layanan.kirimPesananBaru(kunciIdempotensi, permintaan)
    }

    /** Ambil 50 pesanan per halaman. Isi [idSebelum] dengan nilai sebelum_berikutnya untuk halaman lanjutan. */
    suspend fun ambilDaftarPesanan(
        idSebelum: Long? = null,
        tanggalAwal: String? = null,
        tanggalAkhir: String? = null
    ): HasilApi<ResponDaftarPesanan> = panggilApiDenganAman {
        layanan.ambilDaftarPesanan(idSebelum, tanggalAwal, tanggalAkhir)
    }

    /** Mengambil detail lengkap satu pesanan (termasuk daftar item dan total rupiah) berdasarkan ID. */
    suspend fun ambilDetailPesanan(idPesanan: Long): HasilApi<Pesanan> =
        ambilPesananDariRespon { layanan.ambilDetailPesanan(idPesanan) }

    /** Mengirim permintaan PATCH ke server untuk mengubah status pesanan ke statusBaru. */
    suspend fun ubahStatusPesanan(idPesanan: Long, statusBaru: StatusPesanan): HasilApi<Pesanan> =
        ambilPesananDariRespon {
            layanan.ubahStatusPesanan(idPesanan, PermintaanUbahStatus(statusBaru.nilaiDiApi))
        }

    private suspend fun ambilPesananDariRespon(
        pemanggilan: suspend () -> Response<ResponPesanan>
    ): HasilApi<Pesanan> {
        return when (val hasil = panggilApiDenganAman(pemanggilan)) {
            is HasilApi.Berhasil -> HasilApi.Berhasil(hasil.data.pesanan, hasil.kodeHttp)
            is HasilApi.Gagal -> hasil
        }
    }
}
