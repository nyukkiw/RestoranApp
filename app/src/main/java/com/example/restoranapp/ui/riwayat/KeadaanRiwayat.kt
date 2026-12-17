package com.example.restoranapp.ui.riwayat

import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.data.model.StatusPesanan

/** Satu baris pada daftar Riwayat beserta status apakah permintaan ubah statusnya sedang berjalan. */
data class ItemRiwayat(
    val pesanan: Pesanan,
    val sedangUbahStatus: Boolean = false
)

/** Pemberitahuan satu kali saat status pesanan berhasil diubah langsung dari daftar Riwayat. */
data class NotifikasiStatusBerhasil(
    val idPesanan: Long,
    val statusBaru: StatusPesanan
)

/**
 * Seluruh keadaan layar Riwayat dalam satu objek.
 * [daftarPesanan] tetap dipertahankan bila muat ulang gagal agar layar tidak kosong.
 */
data class KeadaanRiwayat(
    val sedangMemuat: Boolean = false,
    val sedangMemuatBerikutnya: Boolean = false,
    val sudahPernahDimuat: Boolean = false,
    val daftarPesanan: List<Pesanan> = emptyList(),
    val filterStatus: StatusPesanan? = null,
    val idHalamanBerikutnya: Long? = null,
    val idSedangUbahStatus: Set<Long> = emptySet(),
    val notifikasiStatusBerhasil: NotifikasiStatusBerhasil? = null,
    val pesanKesalahan: String? = null,
    val pesanKesalahanMuatLagi: String? = null
) {
    /** Mengembalikan daftar pesanan yang sudah disaring sesuai filterStatus yang dipilih pengguna. */
    val daftarTampil: List<Pesanan>
        get() = if (filterStatus == null) {
            daftarPesanan
        } else {
            daftarPesanan.filter { it.statusPesanan == filterStatus }
        }

    /** Daftar item siap tampil untuk AdapterRiwayat lengkap dengan status proses ubah status per kartu. */
    val daftarItemTampil: List<ItemRiwayat>
        get() = daftarTampil.map { pesanan ->
            ItemRiwayat(
                pesanan = pesanan,
                sedangUbahStatus = pesanan.id in idSedangUbahStatus
            )
        }
}
