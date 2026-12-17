package com.example.restoranapp.data.model

/**
 * Status pesanan beserta aturan perpindahannya:
 * baru -> diproses atau dibatalkan, diproses -> selesai, selebihnya tidak bisa diubah.
 */
enum class StatusPesanan(val nilaiDiApi: String) {
    BARU("baru"),
    DIPROSES("diproses"),
    SELESAI("selesai"),
    DIBATALKAN("dibatalkan");

    /** Mengembalikan daftar status tujuan yang diperbolehkan dari status saat ini. */
    fun statusTujuanYangBoleh(): List<StatusPesanan> = when (this) {
        BARU -> listOf(DIPROSES, DIBATALKAN)
        DIPROSES -> listOf(SELESAI)
        SELESAI, DIBATALKAN -> emptyList()
    }

    companion object {
        fun dariNilaiApi(nilai: String?): StatusPesanan? =
            entries.firstOrNull { it.nilaiDiApi == nilai }
    }
}
