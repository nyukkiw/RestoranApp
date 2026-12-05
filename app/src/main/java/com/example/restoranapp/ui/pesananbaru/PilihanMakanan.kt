package com.example.restoranapp.ui.pesananbaru

import com.example.restoranapp.data.model.Makanan

/** Satu baris di form pesanan. [jumlahPorsiTeks] disimpan sebagai teks agar isian pengguna apa adanya bisa divalidasi. */
data class PilihanMakanan(
    val makanan: Makanan,
    val jumlahPorsiTeks: String = ""
)
