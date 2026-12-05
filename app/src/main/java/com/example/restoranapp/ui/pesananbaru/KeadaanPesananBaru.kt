package com.example.restoranapp.ui.pesananbaru

import com.example.restoranapp.data.model.Pesanan

/** Pesanan yang sudah dicatat server. [sudahTercatatSebelumnya] true bila server membalas 200 (kiriman ulang). */
data class HasilPesananTercatat(
    val pesanan: Pesanan,
    val sudahTercatatSebelumnya: Boolean
)

data class KeadaanPesananBaru(
    val sedangMemuatMenu: Boolean = true,
    val pesanKesalahanMenu: String? = null,
    val daftarPilihan: List<PilihanMakanan> = emptyList(),
    val nomorMejaTeks: String = "",
    val pesanNomorMeja: String? = null,
    val pesanItem: String? = null,
    val sedangMengirim: Boolean = false,
    val pesanKesalahanKirim: String? = null,
    /** True bila pengiriman terakhir gagal karena koneksi, sehingga tombol berubah menjadi "Kirim ulang". */
    val perluKirimUlang: Boolean = false,
    val hasilPesanan: HasilPesananTercatat? = null
)
