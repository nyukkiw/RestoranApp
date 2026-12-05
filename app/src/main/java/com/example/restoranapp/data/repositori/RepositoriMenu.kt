package com.example.restoranapp.data.repositori

import com.example.restoranapp.data.jaringan.KlienRestoran
import com.example.restoranapp.data.jaringan.LayananRestoran
import com.example.restoranapp.data.model.Makanan

class RepositoriMenu(
    private val layanan: LayananRestoran = KlienRestoran.layananRestoran
) {

    suspend fun ambilDaftarMenu(): HasilApi<List<Makanan>> {
        return when (val hasil = panggilApiDenganAman { layanan.ambilDaftarMenu() }) {
            is HasilApi.Berhasil -> HasilApi.Berhasil(hasil.data.daftarMakanan, hasil.kodeHttp)
            is HasilApi.Gagal -> hasil
        }
    }
}
