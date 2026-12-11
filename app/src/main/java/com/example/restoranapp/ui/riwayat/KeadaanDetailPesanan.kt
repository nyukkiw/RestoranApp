package com.example.restoranapp.ui.riwayat

import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.data.model.StatusPesanan

/** Seluruh keadaan lembar Detail Pesanan dan ubah status. */
data class KeadaanDetailPesanan(
    val sedangMemuat: Boolean = false,
    val sedangMengubahStatus: Boolean = false,
    val pesanan: Pesanan? = null,
    val pesanKesalahan: String? = null,
    val pesanKesalahanStatus: String? = null,
    val statusBaruBerhasil: StatusPesanan? = null
)
