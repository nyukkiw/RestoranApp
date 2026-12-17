package com.example.restoranapp.ui.riwayat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoranapp.data.model.StatusPesanan
import com.example.restoranapp.data.repositori.HasilApi
import com.example.restoranapp.data.repositori.RepositoriPesanan
import kotlinx.coroutines.launch

class DetailPesananViewModel(
    private val repositoriPesanan: RepositoriPesanan = RepositoriPesanan()
) : ViewModel() {

    private val _keadaan = MutableLiveData(KeadaanDetailPesanan())
    val keadaan: LiveData<KeadaanDetailPesanan> = _keadaan

    private var idPesananAktif: Long? = null

    fun muatJikaBelum(idPesanan: Long) {
        if (idPesananAktif == idPesanan && _keadaan.value?.pesanan != null) return
        idPesananAktif = idPesanan
        muatDetail(idPesanan)
    }

    fun muatDetail(idPesanan: Long) {
        val saatIni = _keadaan.value ?: KeadaanDetailPesanan()
        if (saatIni.sedangMemuat) return

        idPesananAktif = idPesanan
        _keadaan.value = saatIni.copy(
            sedangMemuat = true,
            pesanKesalahan = null,
            pesanKesalahanStatus = null
        )

        viewModelScope.launch {
            when (val hasil = repositoriPesanan.ambilDetailPesanan(idPesanan)) {
                is HasilApi.Berhasil -> {
                    val terbaru = _keadaan.value ?: saatIni
                    _keadaan.value = terbaru.copy(
                        sedangMemuat = false,
                        pesanan = hasil.data,
                        pesanKesalahan = null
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

    /** Memvalidasi aturan perpindahan status lalu mengirim PATCH ke server untuk mengubah status pesanan. */
    fun ubahStatus(statusBaru: StatusPesanan) {
        val saatIni = _keadaan.value ?: return
        val pesananSaatIni = saatIni.pesanan ?: return
        if (saatIni.sedangMengubahStatus || saatIni.sedangMemuat) return

        val tujuanBoleh = pesananSaatIni.statusPesanan?.statusTujuanYangBoleh().orEmpty()
        if (statusBaru !in tujuanBoleh) return

        _keadaan.value = saatIni.copy(
            sedangMengubahStatus = true,
            pesanKesalahanStatus = null,
            statusBaruBerhasil = null
        )

        viewModelScope.launch {
            when (val hasil = repositoriPesanan.ubahStatusPesanan(pesananSaatIni.id, statusBaru)) {
                is HasilApi.Berhasil -> {
                    val pesananTerbaru = hasil.data.copy(
                        dibuatPada = hasil.data.dibuatPada ?: pesananSaatIni.dibuatPada,
                        daftarItem = hasil.data.daftarItem ?: pesananSaatIni.daftarItem,
                        totalRupiah = hasil.data.totalRupiah ?: pesananSaatIni.totalRupiah
                    )
                    _keadaan.value = KeadaanDetailPesanan(
                        pesanan = pesananTerbaru,
                        statusBaruBerhasil = pesananTerbaru.statusPesanan ?: statusBaru
                    )
                }
                is HasilApi.Gagal -> {
                    val terbaru = _keadaan.value ?: saatIni
                    _keadaan.value = terbaru.copy(
                        sedangMengubahStatus = false,
                        pesanKesalahanStatus = hasil.pesan
                    )
                }
            }
        }
    }
}
