package com.example.restoranapp.ui.pesananbaru

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoranapp.data.model.Makanan
import com.example.restoranapp.data.model.PermintaanPesananBaru
import com.example.restoranapp.data.repositori.HasilApi
import com.example.restoranapp.data.repositori.JenisKegagalan
import com.example.restoranapp.data.repositori.RepositoriMenu
import com.example.restoranapp.data.repositori.RepositoriPesanan
import java.util.UUID
import kotlinx.coroutines.launch

private const val KODE_HTTP_SUDAH_TERCATAT = 200

class PesananBaruViewModel(
    private val repositoriMenu: RepositoriMenu = RepositoriMenu(),
    private val repositoriPesanan: RepositoriPesanan = RepositoriPesanan()
) : ViewModel() {

    private val _keadaan = MutableLiveData(KeadaanPesananBaru())
    val keadaan: LiveData<KeadaanPesananBaru> = _keadaan

    private var daftarMakanan: List<Makanan> = emptyList()
    private var nomorMejaTeks: String = ""
    private val jumlahPorsiTeksPerKode = mutableMapOf<String, String>()

    // Kunci idempotensi dipakai ulang hanya jika isi pesanan persis sama dengan kiriman sebelumnya.
    private var kunciIdempotensiAktif: String? = null
    private var permintaanTerakhirDikirim: PermintaanPesananBaru? = null

    init {
        muatMenu()
    }

    fun muatMenu() {
        _keadaan.value = buatKeadaan(sedangMemuatMenu = true)
        viewModelScope.launch {
            when (val hasil = repositoriMenu.ambilDaftarMenu()) {
                is HasilApi.Berhasil -> {
                    daftarMakanan = hasil.data
                    _keadaan.value = buatKeadaan()
                }
                is HasilApi.Gagal -> _keadaan.value = buatKeadaan(pesanKesalahanMenu = hasil.pesan)
            }
        }
    }

    // Dua fungsi di bawah hanya mencatat isian. Tidak memicu penggambaran ulang agar kursor tidak melompat.
    fun ubahNomorMeja(teks: String) {
        nomorMejaTeks = teks
    }

    fun ubahJumlahPorsi(kodeMakanan: String, teks: String) {
        jumlahPorsiTeksPerKode[kodeMakanan] = teks
    }

    fun kirimPesanan() {
        val keadaanSaatIni = _keadaan.value ?: return
        if (keadaanSaatIni.sedangMengirim) return // cegah klik ganda

        when (val hasilValidasi = ValidatorPesanan.validasi(nomorMejaTeks, buatDaftarPilihan())) {
            is ValidatorPesanan.Hasil.TidakValid -> _keadaan.value = buatKeadaan(
                pesanNomorMeja = hasilValidasi.pesanNomorMeja,
                pesanItem = hasilValidasi.pesanItem
            )
            is ValidatorPesanan.Hasil.Valid -> kirimPermintaan(hasilValidasi.permintaan)
        }
    }

    private fun kirimPermintaan(permintaan: PermintaanPesananBaru) {
        val kunci = tentukanKunciIdempotensi(permintaan)
        _keadaan.value = buatKeadaan(sedangMengirim = true)

        viewModelScope.launch {
            when (val hasil = repositoriPesanan.kirimPesananBaru(kunci, permintaan)) {
                is HasilApi.Berhasil -> {
                    kunciIdempotensiAktif = null
                    permintaanTerakhirDikirim = null
                    _keadaan.value = buatKeadaan(
                        hasilPesanan = HasilPesananTercatat(
                            pesanan = hasil.data,
                            sudahTercatatSebelumnya = hasil.kodeHttp == KODE_HTTP_SUDAH_TERCATAT
                        )
                    )
                }
                is HasilApi.Gagal -> _keadaan.value = buatKeadaan(
                    pesanKesalahanKirim = hasil.pesan,
                    perluKirimUlang = hasil.jenis == JenisKegagalan.KONEKSI
                )
            }
        }
    }

    private fun tentukanKunciIdempotensi(permintaan: PermintaanPesananBaru): String {
        val kunciLama = kunciIdempotensiAktif
        if (kunciLama != null && permintaan == permintaanTerakhirDikirim) return kunciLama

        val kunciBaru = UUID.randomUUID().toString()
        kunciIdempotensiAktif = kunciBaru
        permintaanTerakhirDikirim = permintaan
        return kunciBaru
    }

    /** Mengosongkan form untuk pesanan berikutnya. Kunci idempotensi baru dibuat saat dikirim. */
    fun mulaiPesananBaru() {
        nomorMejaTeks = ""
        jumlahPorsiTeksPerKode.clear()
        kunciIdempotensiAktif = null
        permintaanTerakhirDikirim = null
        _keadaan.value = buatKeadaan()
    }

    private fun buatDaftarPilihan(): List<PilihanMakanan> = daftarMakanan.map { makanan ->
        PilihanMakanan(makanan, jumlahPorsiTeksPerKode[makanan.kodeMakanan].orEmpty())
    }

    private fun buatKeadaan(
        sedangMemuatMenu: Boolean = false,
        pesanKesalahanMenu: String? = null,
        pesanNomorMeja: String? = null,
        pesanItem: String? = null,
        sedangMengirim: Boolean = false,
        pesanKesalahanKirim: String? = null,
        perluKirimUlang: Boolean = false,
        hasilPesanan: HasilPesananTercatat? = null
    ) = KeadaanPesananBaru(
        sedangMemuatMenu = sedangMemuatMenu,
        pesanKesalahanMenu = pesanKesalahanMenu,
        daftarPilihan = buatDaftarPilihan(),
        nomorMejaTeks = nomorMejaTeks,
        pesanNomorMeja = pesanNomorMeja,
        pesanItem = pesanItem,
        sedangMengirim = sedangMengirim,
        pesanKesalahanKirim = pesanKesalahanKirim,
        perluKirimUlang = perluKirimUlang,
        hasilPesanan = hasilPesanan
    )
}
