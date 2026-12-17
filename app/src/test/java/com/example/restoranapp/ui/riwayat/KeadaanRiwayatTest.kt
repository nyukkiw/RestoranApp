package com.example.restoranapp.ui.riwayat

import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.data.model.StatusPesanan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeadaanRiwayatTest {

    private fun buatPesanan(id: Long, status: StatusPesanan) = Pesanan(
        id = id,
        nomorMeja = id.toInt(),
        status = status.nilaiDiApi,
        totalRupiah = null,
        dibuatPada = "2026-12-12T14:31:00Z",
        daftarItem = null
    )

    @Test
    fun daftarItemTampil_menandaiPesananYangSedangDiubahStatusnya() {
        val keadaan = KeadaanRiwayat(
            daftarPesanan = listOf(
                buatPesanan(10L, StatusPesanan.BARU),
                buatPesanan(11L, StatusPesanan.DIPROSES),
                buatPesanan(12L, StatusPesanan.SELESAI)
            ),
            idSedangUbahStatus = setOf(11L)
        )

        val hasil = keadaan.daftarItemTampil

        assertEquals(3, hasil.size)
        assertFalse(hasil[0].sedangUbahStatus)
        assertTrue(hasil[1].sedangUbahStatus)
        assertFalse(hasil[2].sedangUbahStatus)
    }

    @Test
    fun daftarItemTampil_mengikutiFilterStatusAktif() {
        val keadaan = KeadaanRiwayat(
            daftarPesanan = listOf(
                buatPesanan(10L, StatusPesanan.BARU),
                buatPesanan(11L, StatusPesanan.DIPROSES),
                buatPesanan(12L, StatusPesanan.BARU)
            ),
            filterStatus = StatusPesanan.BARU,
            idSedangUbahStatus = setOf(12L)
        )

        val hasil = keadaan.daftarItemTampil

        assertEquals(listOf(10L, 12L), hasil.map { it.pesanan.id })
        assertFalse(hasil[0].sedangUbahStatus)
        assertTrue(hasil[1].sedangUbahStatus)
    }
}
