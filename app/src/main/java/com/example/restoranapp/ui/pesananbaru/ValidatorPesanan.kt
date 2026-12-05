package com.example.restoranapp.ui.pesananbaru

import com.example.restoranapp.data.model.BatasPesanan
import com.example.restoranapp.data.model.ItemPermintaanPesanan
import com.example.restoranapp.data.model.PermintaanPesananBaru

/** Memeriksa isian form sebelum dikirim, sehingga nilai di luar aturan API tidak pernah sampai ke server. */
object ValidatorPesanan {

    sealed interface Hasil {
        data class Valid(val permintaan: PermintaanPesananBaru) : Hasil
        data class TidakValid(val pesanNomorMeja: String?, val pesanItem: String?) : Hasil
    }

    private const val PESAN_NOMOR_MEJA =
        "Nomor meja harus bilangan bulat ${BatasPesanan.NILAI_MINIMAL}–${BatasPesanan.NILAI_MAKSIMAL}."
    private const val PESAN_BELUM_PILIH_MAKANAN = "Pilih minimal satu makanan."
    private const val PESAN_TERLALU_BANYAK_JENIS =
        "Maksimal ${BatasPesanan.JENIS_MAKANAN_MAKSIMAL} jenis makanan dalam satu pesanan."

    fun validasi(nomorMejaTeks: String, daftarPilihan: List<PilihanMakanan>): Hasil {
        val nomorMeja = bacaBilanganDalamBatas(nomorMejaTeks)
        val pesanNomorMeja = if (nomorMeja == null) PESAN_NOMOR_MEJA else null

        val hasilItem = kumpulkanItemPesanan(daftarPilihan)
        val pesanItem = hasilItem.pesanKesalahan

        if (nomorMeja == null || hasilItem.daftarItem == null) {
            return Hasil.TidakValid(pesanNomorMeja, pesanItem)
        }
        return Hasil.Valid(PermintaanPesananBaru(nomorMeja, hasilItem.daftarItem))
    }

    private class HasilKumpulItem(val daftarItem: List<ItemPermintaanPesanan>?, val pesanKesalahan: String?)

    private fun kumpulkanItemPesanan(daftarPilihan: List<PilihanMakanan>): HasilKumpulItem {
        val porsiPerKode = LinkedHashMap<String, Int>()

        for (pilihan in daftarPilihan) {
            val teks = pilihan.jumlahPorsiTeks.trim()
            if (teks.isEmpty() || teks == "0") continue

            val jumlahPorsi = teks.toIntOrNull()
            if (jumlahPorsi == null || jumlahPorsi < BatasPesanan.NILAI_MINIMAL) {
                return kesalahanPorsi(pilihan)
            }
            // Porsi dengan kode sama digabung dulu, baru jumlah akhirnya divalidasi.
            val jumlahGabungan = (porsiPerKode[pilihan.makanan.kodeMakanan] ?: 0) + jumlahPorsi
            if (jumlahGabungan > BatasPesanan.NILAI_MAKSIMAL) {
                return kesalahanPorsi(pilihan)
            }
            porsiPerKode[pilihan.makanan.kodeMakanan] = jumlahGabungan
        }

        return when {
            porsiPerKode.isEmpty() -> HasilKumpulItem(null, PESAN_BELUM_PILIH_MAKANAN)
            porsiPerKode.size > BatasPesanan.JENIS_MAKANAN_MAKSIMAL -> HasilKumpulItem(null, PESAN_TERLALU_BANYAK_JENIS)
            else -> HasilKumpulItem(
                porsiPerKode.map { (kode, porsi) -> ItemPermintaanPesanan(kode, porsi) },
                null
            )
        }
    }

    private fun kesalahanPorsi(pilihan: PilihanMakanan) = HasilKumpulItem(
        null,
        "Jumlah porsi ${pilihan.makanan.namaMakanan} harus bilangan bulat " +
            "${BatasPesanan.NILAI_MINIMAL}–${BatasPesanan.NILAI_MAKSIMAL}."
    )

    private fun bacaBilanganDalamBatas(teks: String): Int? {
        val bilangan = teks.trim().toIntOrNull() ?: return null
        return bilangan.takeIf { it in BatasPesanan.NILAI_MINIMAL..BatasPesanan.NILAI_MAKSIMAL }
    }
}
