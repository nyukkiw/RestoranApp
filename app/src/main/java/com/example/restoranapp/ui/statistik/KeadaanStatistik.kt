package com.example.restoranapp.ui.statistik

import com.example.restoranapp.util.PengolahWaktuWib

enum class PilihanPeriode {
    HARI_INI,
    KEMARIN,
    TUJUH_HARI,
    TANGGAL_PILIHAN
}

/** Seluruh keadaan layar Statistik & Laporan dalam satu objek. */
data class KeadaanStatistik(
    val pilihanPeriode: PilihanPeriode = PilihanPeriode.HARI_INI,
    val tanggalAwalWib: String = PengolahWaktuWib.tanggalHariIniWib(),
    val tanggalAkhirWib: String = PengolahWaktuWib.tanggalHariIniWib(),
    val sedangMemuat: Boolean = false,
    val progresDetailSelesai: Int = 0,
    val progresDetailTotal: Int = 0,
    val sudahPernahDimuat: Boolean = false,
    val ringkasan: RingkasanStatistik? = null,
    val pesanKesalahan: String? = null
)
