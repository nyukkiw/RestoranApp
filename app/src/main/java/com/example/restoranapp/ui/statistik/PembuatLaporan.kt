package com.example.restoranapp.ui.statistik

import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.util.PengolahWaktuWib
import com.example.restoranapp.util.formatRupiah
import com.example.restoranapp.util.labelStatusPesanan

/** Membentuk laporan penjualan siap bagikan (teks) dan siap ekspor (CSV) berbasis WIB. */
object PembuatLaporan {

    private const val BOM_UTF8 = "\uFEFF"

    fun buatLabelPeriode(tanggalAwalWib: String, tanggalAkhirWib: String): String {
        val awal = PengolahWaktuWib.formatTanggalTampilan(tanggalAwalWib)
        return if (tanggalAwalWib == tanggalAkhirWib) {
            "$awal (WIB)"
        } else {
            val akhir = PengolahWaktuWib.formatTanggalTampilan(tanggalAkhirWib)
            "$awal - $akhir (WIB)"
        }
    }

    fun buatNamaFileCsv(tanggalAwalWib: String, tanggalAkhirWib: String): String =
        if (tanggalAwalWib == tanggalAkhirWib) {
            "laporan_restoran_$tanggalAwalWib.csv"
        } else {
            "laporan_restoran_${tanggalAwalWib}_sd_$tanggalAkhirWib.csv"
        }

    /** Menyusun laporan penjualan berbentuk teks terstruktur (ringkasan, rekap menu, dan daftar transaksi WIB). */
    fun buatLaporanTeks(ringkasan: RingkasanStatistik): String = buildString {
        appendLine("LAPORAN PENJUALAN RESTORAN")
        appendLine("Periode: ${buatLabelPeriode(ringkasan.tanggalAwalWib, ringkasan.tanggalAkhirWib)}")
        appendLine("========================================")
        appendLine("RINGKASAN PESANAN")
        appendLine("- Total pesanan    : ${ringkasan.totalPesanan}")
        appendLine("- Baru             : ${ringkasan.jumlahBaru}")
        appendLine("- Diproses         : ${ringkasan.jumlahDiproses}")
        appendLine("- Selesai          : ${ringkasan.jumlahSelesai}")
        appendLine("- Dibatalkan       : ${ringkasan.jumlahDibatalkan}")
        appendLine()
        appendLine("RINGKASAN PENDAPATAN")
        appendLine("- Pendapatan selesai   : ${formatRupiah(ringkasan.pendapatanSelesaiRupiah)}")
        appendLine("- Nilai pesanan aktif  : ${formatRupiah(ringkasan.nilaiPesananAktifRupiah)}")
        appendLine("- Total non-batal      : ${formatRupiah(ringkasan.totalOmzetNonBatalRupiah)}")
        appendLine("- Rata-rata selesai    : ${formatRupiah(ringkasan.rataRataPesananSelesaiRupiah)}")
        appendLine("- Total porsi terjual  : ${ringkasan.totalPorsiTerjual} porsi")

        if (ringkasan.jumlahDetailGagal > 0) {
            appendLine()
            appendLine(
                "Catatan: ${ringkasan.jumlahDetailGagal} detail pesanan gagal dimuat, " +
                    "sehingga angka pendapatan dan rekap menu mungkin belum lengkap."
            )
        }

        if (ringkasan.rekapHarian.size > 1) {
            appendLine()
            appendLine("REKAP HARIAN (WIB)")
            for (hari in ringkasan.rekapHarian) {
                val tanggal = PengolahWaktuWib.formatTanggalTampilan(hari.tanggalWib)
                appendLine(
                    "- $tanggal: ${hari.totalPesanan} pesanan " +
                        "(${hari.jumlahSelesai} selesai), " +
                        "Pendapatan ${formatRupiah(hari.pendapatanSelesaiRupiah)}"
                )
            }
        }

        if (ringkasan.rekapMenu.isNotEmpty()) {
            appendLine()
            appendLine("REKAP MENU TERJUAL (NON-BATAL)")
            ringkasan.rekapMenu.forEachIndexed { indeks, menu ->
                appendLine(
                    "${indeks + 1}. ${menu.namaMakanan} (${menu.kodeMakanan}) - " +
                        "${menu.totalPorsi} porsi - ${formatRupiah(menu.totalPendapatanRupiah)}"
                )
            }
        }

        if (ringkasan.daftarPesanan.isNotEmpty()) {
            appendLine()
            appendLine("DAFTAR TRANSAKSI")
            for (pesanan in ringkasan.daftarPesanan) {
                val waktu = PengolahWaktuWib.formatTampilanWib(pesanan.dibuatPada)
                val status = labelStatusPesanan(pesanan.statusPesanan, pesanan.status)
                val total = PenghitungStatistik.hitungTotalPesanan(pesanan)?.let(::formatRupiah) ?: "-"
                appendLine("- #${pesanan.id} | Meja ${pesanan.nomorMeja} | $status | $total | $waktu")
            }
        }
    }.trimEnd()

    /** Menyusun laporan penjualan berformat CSV dengan UTF-8 BOM dan escaping RFC 4180 untuk ekspor berkas. */
    fun buatLaporanCsv(ringkasan: RingkasanStatistik): String = buildString {
        append(BOM_UTF8)
        appendLine("ID Pesanan,Tanggal WIB,Jam WIB,Nomor Meja,Status,Total Rupiah,Rincian Item")
        for (pesanan in ringkasan.daftarPesanan) {
            val tanggalWib = PengolahWaktuWib.keTanggalWib(pesanan.dibuatPada) ?: "-"
            val jamWib = PengolahWaktuWib.formatJamWib(pesanan.dibuatPada)
            val status = labelStatusPesanan(pesanan.statusPesanan, pesanan.status)
            val total = PenghitungStatistik.hitungTotalPesanan(pesanan)?.toString().orEmpty()
            val rincianItem = ringkasItemPesanan(pesanan)
            appendLine(
                listOf(
                    pesanan.id.toString(),
                    tanggalWib,
                    jamWib,
                    pesanan.nomorMeja.toString(),
                    status,
                    total,
                    rincianItem
                ).joinToString(",") { escapeCsv(it) }
            )
        }

        appendLine()
        appendLine("Ringkasan,Nilai")
        appendLine("${escapeCsv("Periode")},${escapeCsv(buatLabelPeriode(ringkasan.tanggalAwalWib, ringkasan.tanggalAkhirWib))}")
        appendLine("Total Pesanan,${ringkasan.totalPesanan}")
        appendLine("Baru,${ringkasan.jumlahBaru}")
        appendLine("Diproses,${ringkasan.jumlahDiproses}")
        appendLine("Selesai,${ringkasan.jumlahSelesai}")
        appendLine("Dibatalkan,${ringkasan.jumlahDibatalkan}")
        appendLine("Pendapatan Selesai (Rp),${ringkasan.pendapatanSelesaiRupiah}")
        appendLine("Nilai Pesanan Aktif (Rp),${ringkasan.nilaiPesananAktifRupiah}")
        appendLine("Total Non-Batal (Rp),${ringkasan.totalOmzetNonBatalRupiah}")
        appendLine("Total Porsi Terjual,${ringkasan.totalPorsiTerjual}")
    }

    private fun ringkasItemPesanan(pesanan: Pesanan): String {
        val daftar = pesanan.daftarItem.orEmpty()
        if (daftar.isEmpty()) return "-"
        return daftar.joinToString("; ") { item ->
            val nama = item.namaMakanan?.takeIf { it.isNotBlank() } ?: item.kodeMakanan
            "$nama x${item.jumlahPorsi}"
        }
    }

    private fun escapeCsv(nilai: String): String {
        val perluKutipan = nilai.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (perluKutipan) {
            "\"${nilai.replace("\"", "\"\"")}\""
        } else {
            nilai
        }
    }
}
