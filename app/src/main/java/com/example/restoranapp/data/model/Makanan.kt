package com.example.restoranapp.data.model

import com.google.gson.annotations.SerializedName

data class Makanan(
    @SerializedName("kode_makanan") val kodeMakanan: String,
    @SerializedName("nama_makanan") val namaMakanan: String,
    @SerializedName("harga_rupiah") val hargaRupiah: Long
)

data class ResponDaftarMenu(
    @SerializedName("data") val daftarMakanan: List<Makanan>
)
