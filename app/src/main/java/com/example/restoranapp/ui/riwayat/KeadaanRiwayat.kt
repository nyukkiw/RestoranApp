package com.example.restoranapp.ui.riwayat

import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.data.model.StatusPesanan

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
    val pesanKesalahan: String? = null,
    val pesanKesalahanMuatLagi: String? = null
) {
    val daftarTampil: List<Pesanan>
        get() = if (filterStatus == null) {
            daftarPesanan
        } else {
            daftarPesanan.filter { it.statusPesanan == filterStatus }
        }
}
