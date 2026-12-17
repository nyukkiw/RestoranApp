package com.example.restoranapp.ui.statistik

import com.example.restoranapp.data.model.ItemPesanan
import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.data.model.StatusPesanan
import com.example.restoranapp.util.PengolahWaktuWib

data class RekapMenuTerjual(
    val kodeMakanan: String,
    val namaMakanan: String,
    val totalPorsi: Int,
    val totalPendapatanRupiah: Long
)

data class RekapHarianWib(
    val tanggalWib: String,
    val totalPesanan: Int,
    val jumlahBaru: Int,
    val jumlahDiproses: Int,
    val jumlahSelesai: Int,
    val jumlahDibatalkan: Int,
    val pendapatanSelesaiRupiah: Long,
    val totalOmzetNonBatalRupiah: Long
)

data class RingkasanStatistik(
    val tanggalAwalWib: String,
    val tanggalAkhirWib: String,
    val totalPesanan: Int = 0,
    val jumlahBaru: Int = 0,
    val jumlahDiproses: Int = 0,
    val jumlahSelesai: Int = 0,
    val jumlahDibatalkan: Int = 0,
    val pendapatanSelesaiRupiah: Long = 0L,
    val nilaiPesananAktifRupiah: Long = 0L,
    val rataRataPesananSelesaiRupiah: Long = 0L,
    val totalPorsiTerjual: Int = 0,
    val rekapMenu: List<RekapMenuTerjual> = emptyList(),
    val rekapHarian: List<RekapHarianWib> = emptyList(),
    val daftarPesanan: List<Pesanan> = emptyList(),
    val jumlahDetailGagal: Int = 0
) {
    val totalOmzetNonBatalRupiah: Long
        get() = pendapatanSelesaiRupiah + nilaiPesananAktifRupiah
}

/**
 * Menghitung statistik dan data laporan dari daftar pesanan yang sudah dilengkapi detailnya.
 * Semua pengelompokan dan penyaringan tanggal dilakukan dalam zona waktu WIB (Asia/Jakarta).
 */
object PenghitungStatistik {

    /**
     * Menyaring daftar pesanan dari API (yang waktunya UTC) agar hanya pesanan yang jatuh
     * pada rentang tanggal WIB [tanggalAwalWib]..[tanggalAkhirWib] yang dihitung.
     */
    fun saringPesananDalamRentangWib(
        daftarPesanan: List<Pesanan>,
        tanggalAwalWib: String,
        tanggalAkhirWib: String
    ): List<Pesanan> = daftarPesanan
        .distinctBy { it.id }
        .filter { pesanan ->
            PengolahWaktuWib.apakahDalamRentangWib(
                waktuUtc = pesanan.dibuatPada,
                tanggalAwalWib = tanggalAwalWib,
                tanggalAkhirWib = tanggalAkhirWib
            )
        }

    /**
     * Menghitung ringkasan statistik lengkap.
     * [daftarPesananTersaring] adalah pesanan yang sudah jatuh dalam rentang WIB.
     * [detailPerId] berisi hasil pemanggilan `ambilDetailPesanan(id)` untuk melengkapi total dan item.
     */
    fun hitung(
        tanggalAwalWib: String,
        tanggalAkhirWib: String,
        daftarPesananTersaring: List<Pesanan>,
        detailPerId: Map<Long, Pesanan>,
        jumlahDetailGagal: Int = 0
    ): RingkasanStatistik {
        val pesananLengkap = daftarPesananTersaring
            .map { ringkas -> gabungkanDetail(ringkas, detailPerId[ringkas.id]) }
            .sortedByDescending { it.id }

        var jumlahBaru = 0
        var jumlahDiproses = 0
        var jumlahSelesai = 0
        var jumlahDibatalkan = 0
        var pendapatanSelesai = 0L
        var jumlahSelesaiDenganTotal = 0
        var nilaiPesananAktif = 0L
        var totalPorsiTerjual = 0

        val akumulatorMenu = linkedMapOf<String, AkumulatorMenu>()
        val pesananPerTanggalWib = linkedMapOf<String, MutableList<Pesanan>>()

        for (pesanan in pesananLengkap) {
            val status = pesanan.statusPesanan
            val total = hitungTotalPesanan(pesanan)

            when (status) {
                StatusPesanan.BARU -> {
                    jumlahBaru++
                    if (total != null) nilaiPesananAktif += total
                }
                StatusPesanan.DIPROSES -> {
                    jumlahDiproses++
                    if (total != null) nilaiPesananAktif += total
                }
                StatusPesanan.SELESAI -> {
                    jumlahSelesai++
                    if (total != null) {
                        pendapatanSelesai += total
                        jumlahSelesaiDenganTotal++
                    }
                }
                StatusPesanan.DIBATALKAN -> {
                    jumlahDibatalkan++
                }
                null -> Unit
            }

            if (status != StatusPesanan.DIBATALKAN) {
                for (item in pesanan.daftarItem.orEmpty()) {
                    totalPorsiTerjual += item.jumlahPorsi
                    val subtotal = hitungSubtotalItem(item)
                    val entri = akumulatorMenu.getOrPut(item.kodeMakanan) {
                        AkumulatorMenu(
                            kodeMakanan = item.kodeMakanan,
                            namaMakanan = item.namaMakanan?.takeIf { it.isNotBlank() } ?: item.kodeMakanan
                        )
                    }
                    if (!item.namaMakanan.isNullOrBlank()) {
                        entri.namaMakanan = item.namaMakanan
                    }
                    entri.totalPorsi += item.jumlahPorsi
                    entri.totalPendapatanRupiah += subtotal
                }
            }

            val tanggalWib = PengolahWaktuWib.keTanggalWib(pesanan.dibuatPada) ?: tanggalAwalWib
            pesananPerTanggalWib.getOrPut(tanggalWib) { mutableListOf() }.add(pesanan)
        }

        val rataRataSelesai = if (jumlahSelesaiDenganTotal > 0) {
            pendapatanSelesai / jumlahSelesaiDenganTotal
        } else {
            0L
        }

        val rekapMenu = akumulatorMenu.values
            .map {
                RekapMenuTerjual(
                    kodeMakanan = it.kodeMakanan,
                    namaMakanan = it.namaMakanan,
                    totalPorsi = it.totalPorsi,
                    totalPendapatanRupiah = it.totalPendapatanRupiah
                )
            }
            .sortedWith(
                compareByDescending<RekapMenuTerjual> { it.totalPorsi }
                    .thenByDescending { it.totalPendapatanRupiah }
                    .thenBy { it.namaMakanan }
            )

        val rekapHarian = pesananPerTanggalWib.entries
            .map { (tanggalWib, daftarHariIni) -> buatRekapHarian(tanggalWib, daftarHariIni) }
            .sortedByDescending { it.tanggalWib }

        return RingkasanStatistik(
            tanggalAwalWib = tanggalAwalWib,
            tanggalAkhirWib = tanggalAkhirWib,
            totalPesanan = pesananLengkap.size,
            jumlahBaru = jumlahBaru,
            jumlahDiproses = jumlahDiproses,
            jumlahSelesai = jumlahSelesai,
            jumlahDibatalkan = jumlahDibatalkan,
            pendapatanSelesaiRupiah = pendapatanSelesai,
            nilaiPesananAktifRupiah = nilaiPesananAktif,
            rataRataPesananSelesaiRupiah = rataRataSelesai,
            totalPorsiTerjual = totalPorsiTerjual,
            rekapMenu = rekapMenu,
            rekapHarian = rekapHarian,
            daftarPesanan = pesananLengkap,
            jumlahDetailGagal = jumlahDetailGagal
        )
    }

    private fun buatRekapHarian(tanggalWib: String, daftar: List<Pesanan>): RekapHarianWib {
        var baru = 0
        var diproses = 0
        var selesai = 0
        var dibatalkan = 0
        var pendapatanSelesai = 0L
        var omzetNonBatal = 0L

        for (pesanan in daftar) {
            val total = hitungTotalPesanan(pesanan) ?: 0L
            when (pesanan.statusPesanan) {
                StatusPesanan.BARU -> {
                    baru++
                    omzetNonBatal += total
                }
                StatusPesanan.DIPROSES -> {
                    diproses++
                    omzetNonBatal += total
                }
                StatusPesanan.SELESAI -> {
                    selesai++
                    pendapatanSelesai += total
                    omzetNonBatal += total
                }
                StatusPesanan.DIBATALKAN -> dibatalkan++
                null -> Unit
            }
        }

        return RekapHarianWib(
            tanggalWib = tanggalWib,
            totalPesanan = daftar.size,
            jumlahBaru = baru,
            jumlahDiproses = diproses,
            jumlahSelesai = selesai,
            jumlahDibatalkan = dibatalkan,
            pendapatanSelesaiRupiah = pendapatanSelesai,
            totalOmzetNonBatalRupiah = omzetNonBatal
        )
    }

    private fun gabungkanDetail(ringkas: Pesanan, detail: Pesanan?): Pesanan {
        if (detail == null) return ringkas
        return detail.copy(
            dibuatPada = detail.dibuatPada ?: ringkas.dibuatPada
        )
    }

    /** Menghitung total rupiah satu pesanan dari field totalRupiah, atau menjumlahkan subtotal item bila kosong. */
    fun hitungTotalPesanan(pesanan: Pesanan): Long? {
        if (pesanan.totalRupiah != null) return pesanan.totalRupiah
        val daftarItem = pesanan.daftarItem ?: return null
        return daftarItem.sumOf(::hitungSubtotalItem)
    }

    fun hitungSubtotalItem(item: ItemPesanan): Long {
        if (item.subtotalRupiah != null) return item.subtotalRupiah
        val harga = item.hargaSatuanRupiah ?: return 0L
        return harga * item.jumlahPorsi
    }

    private class AkumulatorMenu(
        val kodeMakanan: String,
        var namaMakanan: String,
        var totalPorsi: Int = 0,
        var totalPendapatanRupiah: Long = 0L
    )
}
