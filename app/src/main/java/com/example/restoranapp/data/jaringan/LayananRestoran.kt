package com.example.restoranapp.data.jaringan

import com.example.restoranapp.data.model.PermintaanPesananBaru
import com.example.restoranapp.data.model.PermintaanUbahStatus
import com.example.restoranapp.data.model.ResponDaftarMenu
import com.example.restoranapp.data.model.ResponDaftarPesanan
import com.example.restoranapp.data.model.ResponPesanan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Daftar endpoint API restoran. Jalur ditulis relatif (tanpa "/" di awal)
 * agar direktori api_restoran pada alamat dasar tetap terpakai.
 * Return-nya dibungkus Response agar kode HTTP (201 atau 200) bisa dibaca.
 */
interface LayananRestoran {

    @GET("menu.php")
    suspend fun ambilDaftarMenu(): Response<ResponDaftarMenu>

    @POST("pesanan.php")
    suspend fun kirimPesananBaru(
        @Header("Idempotency-Key") kunciIdempotensi: String,
        @Body permintaan: PermintaanPesananBaru
    ): Response<ResponPesanan>

    @GET("pesanan.php")
    suspend fun ambilDaftarPesanan(
        @Query("sebelum") idSebelum: Long? = null,
        @Query("tanggal_awal") tanggalAwal: String? = null,
        @Query("tanggal_akhir") tanggalAkhir: String? = null
    ): Response<ResponDaftarPesanan>

    @GET("pesanan.php")
    suspend fun ambilDetailPesanan(
        @Query("id") idPesanan: Long
    ): Response<ResponPesanan>

    @PATCH("pesanan.php")
    suspend fun ubahStatusPesanan(
        @Query("id") idPesanan: Long,
        @Body permintaan: PermintaanUbahStatus
    ): Response<ResponPesanan>
}
