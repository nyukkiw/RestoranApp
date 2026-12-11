package com.example.restoranapp.ui.statistik

import com.example.restoranapp.data.model.ItemPesanan
import com.example.restoranapp.data.model.Pesanan
import org.junit.Assert.assertEquals
import org.junit.Test

class PenghitungStatistikTest {

    private fun pesananRingkas(
        id: Long,
        meja: Int,
        status: String,
        dibuatPada: String
    ) = Pesanan(
        id = id,
        nomorMeja = meja,
        status = status,
        totalRupiah = null,
        dibuatPada = dibuatPada,
        daftarItem = null
    )

    @Test
    fun `penyaringan WIB memasukkan pesanan 17 00 UTC hari sebelumnya dan menolak 17 00 UTC hari ini`() {
        val daftar = listOf(
            pesananRingkas(1, 1, "selesai", "2026-12-04T16:59:59Z"), // 04 Des 23:59:59 WIB -> luar
            pesananRingkas(2, 2, "selesai", "2026-12-04T17:00:00Z"), // 05 Des 00:00:00 WIB -> masuk
            pesananRingkas(3, 3, "baru", "2026-12-05T16:59:59Z"),    // 05 Des 23:59:59 WIB -> masuk
            pesananRingkas(4, 4, "selesai", "2026-12-05T17:00:00Z"), // 06 Des 00:00:00 WIB -> luar
            pesananRingkas(2, 2, "selesai", "2026-12-04T17:00:00Z")  // duplikat ID -> digabung
        )

        val tersaring = PenghitungStatistik.saringPesananDalamRentangWib(
            daftarPesanan = daftar,
            tanggalAwalWib = "2026-12-05",
            tanggalAkhirWib = "2026-12-05"
        )

        assertEquals(listOf(2L, 3L), tersaring.map { it.id })
    }

    @Test
    fun `perhitungan statistik memisahkan pendapatan selesai aktif batal dan rekap menu`() {
        val ringkas = listOf(
            pesananRingkas(10, 1, "selesai", "2026-12-04T18:00:00Z"),    // 05 Des 01:00 WIB
            pesananRingkas(11, 2, "selesai", "2026-12-05T05:00:00Z"),    // 05 Des 12:00 WIB
            pesananRingkas(12, 3, "diproses", "2026-12-05T06:00:00Z"),   // 05 Des 13:00 WIB
            pesananRingkas(13, 4, "baru", "2026-12-05T07:00:00Z"),       // 05 Des 14:00 WIB
            pesananRingkas(14, 5, "dibatalkan", "2026-12-05T08:00:00Z")  // 05 Des 15:00 WIB
        )

        val detailPerId = mapOf(
            10L to ringkas[0].copy(
                totalRupiah = 50_000L,
                daftarItem = listOf(
                    ItemPesanan("M01", "Nasi Goreng", 22_000L, 2, 44_000L),
                    ItemPesanan("M03", "Es Teh", 6_000L, 1, 6_000L)
                )
            ),
            11L to ringkas[1].copy(
                totalRupiah = 30_000L,
                daftarItem = listOf(
                    ItemPesanan("M02", "Mie Goreng", 15_000L, 2, 30_000L)
                )
            ),
            12L to ringkas[2].copy(
                totalRupiah = 22_000L,
                daftarItem = listOf(
                    ItemPesanan("M01", "Nasi Goreng", 22_000L, 1, 22_000L)
                )
            ),
            13L to ringkas[3].copy(
                totalRupiah = 12_000L,
                daftarItem = listOf(
                    ItemPesanan("M03", "Es Teh", 6_000L, 2, 12_000L)
                )
            ),
            14L to ringkas[4].copy(
                totalRupiah = 99_000L,
                daftarItem = listOf(
                    ItemPesanan("M99", "Menu Batal", 99_000L, 1, 99_000L)
                )
            )
        )

        val hasil = PenghitungStatistik.hitung(
            tanggalAwalWib = "2026-12-05",
            tanggalAkhirWib = "2026-12-05",
            daftarPesananTersaring = ringkas,
            detailPerId = detailPerId,
            jumlahDetailGagal = 0
        )

        assertEquals(5, hasil.totalPesanan)
        assertEquals(1, hasil.jumlahBaru)
        assertEquals(1, hasil.jumlahDiproses)
        assertEquals(2, hasil.jumlahSelesai)
        assertEquals(1, hasil.jumlahDibatalkan)
        assertEquals(80_000L, hasil.pendapatanSelesaiRupiah)
        assertEquals(34_000L, hasil.nilaiPesananAktifRupiah)
        assertEquals(114_000L, hasil.totalOmzetNonBatalRupiah)
        assertEquals(40_000L, hasil.rataRataPesananSelesaiRupiah)
        assertEquals(8, hasil.totalPorsiTerjual) // 2+1+2+1+2 (menu batal tidak dihitung)

        // M01 (3 porsi, 66rb) > M03 (3 porsi, 18rb) > M02 (2 porsi, 30rb)
        assertEquals(listOf("M01", "M03", "M02"), hasil.rekapMenu.map { it.kodeMakanan })
        assertEquals(3, hasil.rekapMenu[0].totalPorsi)
        assertEquals(66_000L, hasil.rekapMenu[0].totalPendapatanRupiah)
    }

    @Test
    fun `rekap harian mengelompokkan pesanan berdasarkan tanggal WIB`() {
        val ringkas = listOf(
            pesananRingkas(1, 1, "selesai", "2026-12-04T16:00:00Z"), // 04 Des 23:00 WIB
            pesananRingkas(2, 2, "selesai", "2026-12-04T18:00:00Z")  // 05 Des 01:00 WIB
        )
        val detailPerId = mapOf(
            1L to ringkas[0].copy(totalRupiah = 20_000L, daftarItem = emptyList()),
            2L to ringkas[1].copy(totalRupiah = 35_000L, daftarItem = emptyList())
        )

        val hasil = PenghitungStatistik.hitung(
            tanggalAwalWib = "2026-12-04",
            tanggalAkhirWib = "2026-12-05",
            daftarPesananTersaring = ringkas,
            detailPerId = detailPerId
        )

        assertEquals(2, hasil.rekapHarian.size)
        assertEquals("2026-12-05", hasil.rekapHarian[0].tanggalWib)
        assertEquals(35_000L, hasil.rekapHarian[0].pendapatanSelesaiRupiah)
        assertEquals("2026-12-04", hasil.rekapHarian[1].tanggalWib)
        assertEquals(20_000L, hasil.rekapHarian[1].pendapatanSelesaiRupiah)
    }
}
