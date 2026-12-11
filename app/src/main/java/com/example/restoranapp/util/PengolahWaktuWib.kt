package com.example.restoranapp.util

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Mengonversi waktu UTC dari server menjadi waktu WIB (Asia/Jakarta, UTC+7)
 * dan membantu pembuatan rentang tanggal untuk statistik harian.
 * Menggunakan Calendar & SimpleDateFormat agar aman di minSdk 24 tanpa desugaring.
 */
object PengolahWaktuWib {

    private val ZONA_UTC: TimeZone = TimeZone.getTimeZone("UTC")
    private val ZONA_WIB: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")
    private val LOKAL_INDONESIA: Locale = Locale.forLanguageTag("id-ID")

    private val POLA_ISO_UTC = listOf(
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd HH:mm:ss"
    )

    private val POLA_PECAHAN_DETIK = Regex("\\.\\d+(?=(Z|[+-]\\d{2}:?\\d{2}|$))")

    /**
     * Mem-parse string waktu dari server (UTC, contoh "2026-12-04T15:30:56Z") menjadi epoch millis.
     * Mengembalikan null jika kosong atau formatnya tidak dikenali.
     */
    fun uraiWaktuUtcKeMillis(waktuUtc: String?): Long? {
        val teks = waktuUtc?.trim().orEmpty()
        if (teks.isEmpty()) return null
        val teksNormal = POLA_PECAHAN_DETIK.replace(teks, "")

        for (pola in POLA_ISO_UTC) {
            val format = SimpleDateFormat(pola, Locale.US).apply {
                isLenient = false
                timeZone = ZONA_UTC
            }
            val posisi = ParsePosition(0)
            val tanggal = format.parse(teksNormal, posisi)
            if (tanggal != null && posisi.index == teksNormal.length) {
                return tanggal.time
            }
        }
        return null
    }

    /** Mengambil kunci tanggal WIB berformat "yyyy-MM-dd" dari string waktu UTC. */
    fun keTanggalWib(waktuUtc: String?): String? {
        val millis = uraiWaktuUtcKeMillis(waktuUtc) ?: return null
        return formatTanggalApiWib(millis)
    }

    /** Memformat string waktu UTC menjadi tampilan WIB, contoh "04 Des 2026, 22:30 WIB". */
    fun formatTampilanWib(waktuUtc: String?): String {
        val millis = uraiWaktuUtcKeMillis(waktuUtc) ?: return "-"
        val format = SimpleDateFormat("dd MMM yyyy, HH:mm", LOKAL_INDONESIA).apply {
            timeZone = ZONA_WIB
        }
        return "${format.format(Date(millis))} WIB"
    }

    /** Memformat jam WIB dari waktu UTC, contoh "22:30 WIB". */
    fun formatJamWib(waktuUtc: String?): String {
        val millis = uraiWaktuUtcKeMillis(waktuUtc) ?: return "-"
        val format = SimpleDateFormat("HH:mm", LOKAL_INDONESIA).apply {
            timeZone = ZONA_WIB
        }
        return "${format.format(Date(millis))} WIB"
    }

    /** Mengambil tanggal hari ini dalam zona WIB berformat "yyyy-MM-dd". */
    fun tanggalHariIniWib(sekarangMillis: Long = System.currentTimeMillis()): String =
        formatTanggalApiWib(sekarangMillis)

    /** Menggeser tanggal WIB ("yyyy-MM-dd") sebanyak [selisihHari] hari (bisa negatif). */
    fun geserTanggalWib(tanggalWib: String, selisihHari: Int): String {
        val kalender = kalenderDariTanggalWib(tanggalWib) ?: return tanggalWib
        kalender.add(Calendar.DAY_OF_MONTH, selisihHari)
        return formatTanggalApiWib(kalender.timeInMillis)
    }

    /**
     * Tanggal awal yang aman dikirim ke parameter `tanggal_awal` API saat meminta rentang WIB.
     * Karena WIB adalah UTC+7, jam 00:00..06:59 WIB jatuh pada tanggal sebelumnya di UTC,
     * sehingga permintaan API dimundurkan 1 hari lalu disaring ulang berdasarkan tanggal WIB.
     */
    fun tanggalAwalUntukQueryApi(tanggalAwalWib: String): String =
        geserTanggalWib(tanggalAwalWib, -1)

    /** Memeriksa apakah [waktuUtc] berada dalam rentang inklusif [tanggalAwalWib]..[tanggalAkhirWib] (WIB). */
    fun apakahDalamRentangWib(
        waktuUtc: String?,
        tanggalAwalWib: String,
        tanggalAkhirWib: String
    ): Boolean {
        val tanggalWib = keTanggalWib(waktuUtc) ?: return false
        return tanggalWib >= tanggalAwalWib && tanggalWib <= tanggalAkhirWib
    }

    /** Memformat tanggal "yyyy-MM-dd" menjadi tampilan ramah, contoh "11 Des 2026". */
    fun formatTanggalTampilan(tanggalWib: String): String {
        val kalender = kalenderDariTanggalWib(tanggalWib) ?: return tanggalWib
        val format = SimpleDateFormat("dd MMM yyyy", LOKAL_INDONESIA).apply {
            timeZone = ZONA_WIB
        }
        return format.format(kalender.time)
    }

    /** Membentuk kunci "yyyy-MM-dd" dari komponen tahun, bulan (1..12), dan hari. */
    fun buatTanggalWib(tahun: Int, bulan1Sampai12: Int, hari: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", tahun, bulan1Sampai12, hari)

    /** Mengurai "yyyy-MM-dd" menjadi Triple(tahun, bulan1Sampai12, hari). */
    fun uraiKomponenTanggal(tanggalWib: String): Triple<Int, Int, Int>? {
        val kalender = kalenderDariTanggalWib(tanggalWib) ?: return null
        return Triple(
            kalender.get(Calendar.YEAR),
            kalender.get(Calendar.MONTH) + 1,
            kalender.get(Calendar.DAY_OF_MONTH)
        )
    }

    /** Memformat epoch millis menjadi tanggal "yyyy-MM-dd" di zona WIB. */
    fun formatTanggalApiWib(millis: Long): String {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = ZONA_WIB
        }
        return format.format(Date(millis))
    }

    private fun kalenderDariTanggalWib(tanggalWib: String): Calendar? {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = ZONA_WIB
        }
        val posisi = ParsePosition(0)
        val tanggal = format.parse(tanggalWib, posisi) ?: return null
        if (posisi.index != tanggalWib.length) return null
        return Calendar.getInstance(ZONA_WIB).apply {
            time = tanggal
        }
    }
}
