package com.example.restoranapp.ui.statistik

import com.example.restoranapp.data.model.ItemPesanan
import com.example.restoranapp.data.model.Pesanan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PembuatLaporanTest {

    @Test
    fun `nama file CSV membedakan satu hari dan rentang tanggal`() {
        assertEquals(
            "laporan_restoran_2026-12-05.csv",
            PembuatLaporan.buatNamaFileCsv("2026-12-05", "2026-12-05")
        )
        assertEquals(
            "laporan_restoran_2026-12-01_sd_2026-12-07.csv",
            PembuatLaporan.buatNamaFileCsv("2026-12-01", "2026-12-07")
        )
    }

    @Test
    fun `laporan teks dan CSV memuat data WIB pendapatan dan rincian item`() {
        val pesanan = Pesanan(
            id = 42L,
            nomorMeja = 7,
            status = "selesai",
            totalRupiah = 44_000L,
            dibuatPada = "2026-12-04T17:30:00Z", // 05 Des 2026, 00:30 WIB
            daftarItem = listOf(
                ItemPesanan("M01", "Nasi Goreng, Spesial", 22_000L, 2, 44_000L)
            )
        )
        val ringkasan = PenghitungStatistik.hitung(
            tanggalAwalWib = "2026-12-05",
            tanggalAkhirWib = "2026-12-05",
            daftarPesananTersaring = listOf(pesanan),
            detailPerId = mapOf(42L to pesanan),
            jumlahDetailGagal = 1
        )

        val teks = PembuatLaporan.buatLaporanTeks(ringkasan)
        assertTrue(teks.contains("LAPORAN PENJUALAN RESTORAN"))
        assertTrue(teks.contains("WIB"))
        assertTrue(teks.contains("Rp44.000"))
        assertTrue(teks.contains("Nasi Goreng, Spesial"))
        assertTrue(teks.contains("1 detail pesanan gagal dimuat"))

        val csv = PembuatLaporan.buatLaporanCsv(ringkasan)
        assertTrue(csv.startsWith("\uFEFFID Pesanan,Tanggal WIB,Jam WIB,Nomor Meja,Status,Total Rupiah,Rincian Item"))
        assertTrue(csv.contains("42,2026-12-05,00:30 WIB,7,Selesai,44000,\"Nasi Goreng, Spesial x2\""))
        assertTrue(csv.contains("Pendapatan Selesai (Rp),44000"))
    }
}
