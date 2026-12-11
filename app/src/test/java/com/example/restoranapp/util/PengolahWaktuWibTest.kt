package com.example.restoranapp.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PengolahWaktuWibTest {

    @Test
    fun `waktu UTC lewat jam 17 pindah ke tanggal berikutnya di WIB`() {
        assertEquals("2026-12-04", PengolahWaktuWib.keTanggalWib("2026-12-04T16:59:59Z"))
        assertEquals("2026-12-05", PengolahWaktuWib.keTanggalWib("2026-12-04T17:00:00Z"))
        assertEquals("2026-12-05", PengolahWaktuWib.keTanggalWib("2026-12-04T23:30:00Z"))
    }

    @Test
    fun `format pecahan detik dan spasi tetap terbaca sebagai UTC`() {
        assertEquals("2026-12-05", PengolahWaktuWib.keTanggalWib("2026-12-04T17:15:30.123456Z"))
        assertEquals("2026-12-05", PengolahWaktuWib.keTanggalWib("2026-12-04 18:00:00"))
        assertEquals("2026-12-05", PengolahWaktuWib.keTanggalWib("2026-12-04T17:00:00+00:00"))
    }

    @Test
    fun `waktu kosong atau tidak valid mengembalikan null dan strip`() {
        assertNull(PengolahWaktuWib.keTanggalWib(null))
        assertNull(PengolahWaktuWib.keTanggalWib(""))
        assertNull(PengolahWaktuWib.keTanggalWib("bukan-tanggal"))
        assertEquals("-", PengolahWaktuWib.formatTampilanWib(null))
    }

    @Test
    fun `tampilan jam mengonversi UTC ke WIB tambah 7 jam`() {
        assertEquals("22:30 WIB", PengolahWaktuWib.formatJamWib("2026-12-04T15:30:56Z"))
        assertEquals("00:30 WIB", PengolahWaktuWib.formatJamWib("2026-12-04T17:30:56Z"))
    }

    @Test
    fun `tanggal awal query API dimundurkan satu hari termasuk lintas tahun`() {
        assertEquals("2026-12-04", PengolahWaktuWib.tanggalAwalUntukQueryApi("2026-12-05"))
        assertEquals("2025-12-31", PengolahWaktuWib.tanggalAwalUntukQueryApi("2026-01-01"))
    }

    @Test
    fun `pemeriksaan rentang WIB akurat di batas tengah malam`() {
        assertFalse(PengolahWaktuWib.apakahDalamRentangWib("2026-12-04T16:59:59Z", "2026-12-05", "2026-12-05"))
        assertTrue(PengolahWaktuWib.apakahDalamRentangWib("2026-12-04T17:00:00Z", "2026-12-05", "2026-12-05"))
        assertTrue(PengolahWaktuWib.apakahDalamRentangWib("2026-12-05T16:59:59Z", "2026-12-05", "2026-12-05"))
        assertFalse(PengolahWaktuWib.apakahDalamRentangWib("2026-12-05T17:00:00Z", "2026-12-05", "2026-12-05"))
    }
}
