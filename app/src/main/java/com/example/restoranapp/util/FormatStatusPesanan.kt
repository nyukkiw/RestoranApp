package com.example.restoranapp.util

import com.example.restoranapp.data.model.StatusPesanan

/** Mengubah status API menjadi label bahasa Indonesia yang rapi untuk tampilan dan laporan. */
fun labelStatusPesanan(status: StatusPesanan?, nilaiMentah: String? = null): String = when (status) {
    StatusPesanan.BARU -> "Baru"
    StatusPesanan.DIPROSES -> "Diproses"
    StatusPesanan.SELESAI -> "Selesai"
    StatusPesanan.DIBATALKAN -> "Dibatalkan"
    null -> nilaiMentah?.takeIf { it.isNotBlank() } ?: "-"
}
