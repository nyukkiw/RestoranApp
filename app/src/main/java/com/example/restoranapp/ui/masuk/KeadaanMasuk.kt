package com.example.restoranapp.ui.masuk

sealed interface KeadaanMasuk {
    data object Diam : KeadaanMasuk
    data object Memuat : KeadaanMasuk
    data object Berhasil : KeadaanMasuk
    data class Gagal(val pesan: String) : KeadaanMasuk
}
