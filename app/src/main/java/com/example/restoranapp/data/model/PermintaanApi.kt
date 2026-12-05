package com.example.restoranapp.data.model

import com.google.gson.annotations.SerializedName

data class ItemPermintaanPesanan(
    @SerializedName("kode_makanan") val kodeMakanan: String,
    @SerializedName("jumlah_porsi") val jumlahPorsi: Int
)

data class PermintaanPesananBaru(
    @SerializedName("nomor_meja") val nomorMeja: Int,
    @SerializedName("items") val daftarItem: List<ItemPermintaanPesanan>
)

data class PermintaanUbahStatus(
    @SerializedName("status") val statusBaru: String
)

/** Bentuk respons error dari server. Field "pesan" dipakai untuk status 422. */
data class ResponError(
    @SerializedName("pesan") val pesan: String?
)
