package com.example.restoranapp.ui.pesananbaru

import com.example.restoranapp.data.model.ItemPermintaanPesanan
import com.example.restoranapp.data.model.Makanan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorPesananTest {

    private val nasiGoreng = Makanan("M01", "Nasi Goreng", 22000)
    private val esTeh = Makanan("M03", "Es Teh", 6000)

    private fun pilihan(makanan: Makanan, porsi: String) = PilihanMakanan(makanan, porsi)

    @Test
    fun `isian benar menghasilkan permintaan dengan item yang dipilih saja`() {
        val hasil = ValidatorPesanan.validasi("5", listOf(pilihan(nasiGoreng, "2"), pilihan(esTeh, "")))

        val valid = hasil as ValidatorPesanan.Hasil.Valid
        assertEquals(5, valid.permintaan.nomorMeja)
        assertEquals(listOf(ItemPermintaanPesanan("M01", 2)), valid.permintaan.daftarItem)
    }

    @Test
    fun `nomor meja di luar rentang ditolak`() {
        for (nomorMeja in listOf("0", "1000", "-1", "abc", "")) {
            val hasil = ValidatorPesanan.validasi(nomorMeja, listOf(pilihan(nasiGoreng, "1")))

            val tidakValid = hasil as ValidatorPesanan.Hasil.TidakValid
            assertNotNull("Nomor meja \"$nomorMeja\" seharusnya ditolak", tidakValid.pesanNomorMeja)
        }
    }

    @Test
    fun `batas nomor meja 1 dan 999 diterima`() {
        assertTrue(ValidatorPesanan.validasi("1", listOf(pilihan(nasiGoreng, "1"))) is ValidatorPesanan.Hasil.Valid)
        assertTrue(ValidatorPesanan.validasi("999", listOf(pilihan(nasiGoreng, "999"))) is ValidatorPesanan.Hasil.Valid)
    }

    @Test
    fun `jumlah porsi di luar rentang ditolak`() {
        for (porsi in listOf("1000", "-2", "abc")) {
            val hasil = ValidatorPesanan.validasi("5", listOf(pilihan(nasiGoreng, porsi)))

            val tidakValid = hasil as ValidatorPesanan.Hasil.TidakValid
            assertNull(tidakValid.pesanNomorMeja)
            assertNotNull("Porsi \"$porsi\" seharusnya ditolak", tidakValid.pesanItem)
        }
    }

    @Test
    fun `tanpa makanan terpilih ditolak`() {
        val hasil = ValidatorPesanan.validasi("5", listOf(pilihan(nasiGoreng, ""), pilihan(esTeh, "0")))

        assertNotNull((hasil as ValidatorPesanan.Hasil.TidakValid).pesanItem)
    }

    @Test
    fun `porsi dengan kode sama digabung lalu jumlah akhirnya divalidasi`() {
        val dua = listOf(pilihan(nasiGoreng, "600"), pilihan(nasiGoreng, "400"))
        assertTrue(ValidatorPesanan.validasi("5", dua) is ValidatorPesanan.Hasil.TidakValid)

        val sah = listOf(pilihan(nasiGoreng, "2"), pilihan(nasiGoreng, "3"))
        val valid = ValidatorPesanan.validasi("5", sah) as ValidatorPesanan.Hasil.Valid
        assertEquals(listOf(ItemPermintaanPesanan("M01", 5)), valid.permintaan.daftarItem)
    }
}
