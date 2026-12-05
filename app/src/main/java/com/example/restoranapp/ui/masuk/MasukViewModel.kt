package com.example.restoranapp.ui.masuk

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoranapp.data.jaringan.PenyimpanAkun
import com.example.restoranapp.data.repositori.HasilApi
import com.example.restoranapp.data.repositori.RepositoriPesanan
import kotlinx.coroutines.launch

class MasukViewModel(
    private val repositoriPesanan: RepositoriPesanan = RepositoriPesanan()
) : ViewModel() {

    private val _keadaan = MutableLiveData<KeadaanMasuk>(KeadaanMasuk.Diam)
    val keadaan: LiveData<KeadaanMasuk> = _keadaan

    /**
     * Akun dicoba lewat satu request ke daftar pesanan (endpoint yang dilindungi Basic Auth).
     * Jika ditolak, akun dihapus lagi dari memori.
     */
    fun masuk(namaPengguna: String, kataSandi: String) {
        if (namaPengguna.isBlank() || kataSandi.isBlank()) {
            _keadaan.value = KeadaanMasuk.Gagal(PESAN_ISIAN_KOSONG)
            return
        }

        _keadaan.value = KeadaanMasuk.Memuat
        PenyimpanAkun.simpan(namaPengguna.trim(), kataSandi)

        viewModelScope.launch {
            when (val hasil = repositoriPesanan.ambilDaftarPesanan()) {
                is HasilApi.Berhasil -> _keadaan.value = KeadaanMasuk.Berhasil
                is HasilApi.Gagal -> {
                    PenyimpanAkun.hapus()
                    _keadaan.value = KeadaanMasuk.Gagal(hasil.pesan)
                }
            }
        }
    }

    private companion object {
        const val PESAN_ISIAN_KOSONG = "Username dan kata sandi wajib diisi."
    }
}
