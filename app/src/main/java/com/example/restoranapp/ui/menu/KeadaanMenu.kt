package com.example.restoranapp.ui.menu

import com.example.restoranapp.data.model.Makanan

/**
 * Seluruh keadaan layar Menu dalam satu objek.
 * [daftarMakanan] tetap berisi data terakhir saat pemuatan ulang gagal, sehingga layar tidak kosong.
 */
data class KeadaanMenu(
    val sedangMemuat: Boolean = false,
    val sudahPernahDimuat: Boolean = false,
    val daftarMakanan: List<Makanan> = emptyList(),
    val pesanKesalahan: String? = null
)
