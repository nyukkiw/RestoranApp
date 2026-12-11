package com.example.restoranapp.ui.riwayat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.data.model.StatusPesanan
import com.example.restoranapp.data.repositori.HasilApi
import com.example.restoranapp.data.repositori.RepositoriPesanan
import kotlinx.coroutines.launch

class RiwayatViewModel(
    private val repositoriPesanan: RepositoriPesanan = RepositoriPesanan()
) : ViewModel() {

    private val _keadaan = MutableLiveData(KeadaanRiwayat())
    val keadaan: LiveData<KeadaanRiwayat> = _keadaan

    init {
        muatDaftarAwal()
    }

    fun muatDaftarAwal() {
        val saatIni = _keadaan.value ?: KeadaanRiwayat()
        if (saatIni.sedangMemuat) return

        _keadaan.value = saatIni.copy(
            sedangMemuat = true,
            pesanKesalahan = null,
            pesanKesalahanMuatLagi = null
        )

        viewModelScope.launch {
            when (val hasil = repositoriPesanan.ambilDaftarPesanan()) {
                is HasilApi.Berhasil -> {
                    val terbaru = _keadaan.value ?: saatIni
                    _keadaan.value = terbaru.copy(
                        sedangMemuat = false,
                        sedangMemuatBerikutnya = false,
                        sudahPernahDimuat = true,
                        daftarPesanan = hasil.data.daftarPesanan.distinctBy { it.id },
                        idHalamanBerikutnya = hasil.data.idHalamanBerikutnya,
                        pesanKesalahan = null,
                        pesanKesalahanMuatLagi = null
                    )
                }
                is HasilApi.Gagal -> {
                    val terbaru = _keadaan.value ?: saatIni
                    _keadaan.value = terbaru.copy(
                        sedangMemuat = false,
                        pesanKesalahan = hasil.pesan
                    )
                }
            }
        }
    }

    fun muatHalamanBerikutnya() {
        val saatIni = _keadaan.value ?: return
        val kursor = saatIni.idHalamanBerikutnya ?: return
        if (saatIni.sedangMemuat || saatIni.sedangMemuatBerikutnya) return

        _keadaan.value = saatIni.copy(
            sedangMemuatBerikutnya = true,
            pesanKesalahanMuatLagi = null
        )

        viewModelScope.launch {
            when (val hasil = repositoriPesanan.ambilDaftarPesanan(idSebelum = kursor)) {
                is HasilApi.Berhasil -> {
                    val terbaru = _keadaan.value ?: saatIni
                    val gabungan = (terbaru.daftarPesanan + hasil.data.daftarPesanan)
                        .distinctBy { it.id }
                    val kursorBaru = hasil.data.idHalamanBerikutnya?.takeIf { it != kursor }
                    _keadaan.value = terbaru.copy(
                        sedangMemuatBerikutnya = false,
                        daftarPesanan = gabungan,
                        idHalamanBerikutnya = kursorBaru,
                        pesanKesalahanMuatLagi = null
                    )
                }
                is HasilApi.Gagal -> {
                    val terbaru = _keadaan.value ?: saatIni
                    _keadaan.value = terbaru.copy(
                        sedangMemuatBerikutnya = false,
                        pesanKesalahanMuatLagi = hasil.pesan
                    )
                }
            }
        }
    }

    fun pilihFilterStatus(status: StatusPesanan?) {
        val saatIni = _keadaan.value ?: return
        if (saatIni.filterStatus == status) return
        _keadaan.value = saatIni.copy(filterStatus = status)
    }

    /**
     * Memperbarui satu baris pesanan saat detail berhasil dimuat atau status berhasil diubah,
     * sehingga layar Riwayat langsung menampilkan status (dan total) terbaru tanpa perlu muat ulang penuh.
     */
    fun perbaruiPesanan(pesananTerbaru: Pesanan) {
        val saatIni = _keadaan.value ?: return
        val daftarBaru = saatIni.daftarPesanan.map { lama ->
            if (lama.id == pesananTerbaru.id) {
                pesananTerbaru.copy(dibuatPada = pesananTerbaru.dibuatPada ?: lama.dibuatPada)
            } else {
                lama
            }
        }
        _keadaan.value = saatIni.copy(daftarPesanan = daftarBaru)
    }
}
