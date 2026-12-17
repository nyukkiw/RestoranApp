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

    /** Memuat ulang halaman pertama daftar pesanan (50 data terbaru) dari server. */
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

    /** Memuat halaman riwayat berikutnya memakai kursor idHalamanBerikutnya lalu menggabungkannya tanpa duplikat. */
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

    /** Mengubah status filter aktif pada state layar Riwayat (null berarti menampilkan semua status). */
    fun pilihFilterStatus(status: StatusPesanan?) {
        val saatIni = _keadaan.value ?: return
        if (saatIni.filterStatus == status) return
        _keadaan.value = saatIni.copy(filterStatus = status)
    }

    /**
     * Mengubah status satu pesanan langsung dari daftar Riwayat sesuai aturan perpindahan status,
     * lalu memperbarui kartu terkait begitu server mengembalikan status terbaru.
     */
    fun ubahStatusPesanan(pesanan: Pesanan, statusBaru: StatusPesanan) {
        val saatIni = _keadaan.value ?: return
        if (pesanan.id in saatIni.idSedangUbahStatus) return

        val pesananTerkini = saatIni.daftarPesanan.find { it.id == pesanan.id } ?: pesanan
        val tujuanBoleh = pesananTerkini.statusPesanan?.statusTujuanYangBoleh().orEmpty()
        if (statusBaru !in tujuanBoleh) return

        _keadaan.value = saatIni.copy(
            idSedangUbahStatus = saatIni.idSedangUbahStatus + pesanan.id,
            notifikasiStatusBerhasil = null,
            pesanKesalahan = null
        )

        viewModelScope.launch {
            when (val hasil = repositoriPesanan.ubahStatusPesanan(pesanan.id, statusBaru)) {
                is HasilApi.Berhasil -> {
                    val terbaru = _keadaan.value ?: saatIni
                    val daftarBaru = terbaru.daftarPesanan.map { lama ->
                        if (lama.id == pesanan.id) {
                            hasil.data.copy(
                                dibuatPada = hasil.data.dibuatPada ?: lama.dibuatPada,
                                daftarItem = hasil.data.daftarItem ?: lama.daftarItem,
                                totalRupiah = hasil.data.totalRupiah ?: lama.totalRupiah
                            )
                        } else {
                            lama
                        }
                    }
                    val statusTercatat = hasil.data.statusPesanan ?: statusBaru
                    _keadaan.value = terbaru.copy(
                        daftarPesanan = daftarBaru,
                        idSedangUbahStatus = terbaru.idSedangUbahStatus - pesanan.id,
                        notifikasiStatusBerhasil = NotifikasiStatusBerhasil(pesanan.id, statusTercatat),
                        pesanKesalahan = null
                    )
                }
                is HasilApi.Gagal -> {
                    val terbaru = _keadaan.value ?: saatIni
                    _keadaan.value = terbaru.copy(
                        idSedangUbahStatus = terbaru.idSedangUbahStatus - pesanan.id,
                        pesanKesalahan = hasil.pesan
                    )
                }
            }
        }
    }

    /** Menghapus notifikasi status berhasil setelah ditampilkan di layar agar tidak muncul berulang. */
    fun tandaiNotifikasiStatusDibaca() {
        val saatIni = _keadaan.value ?: return
        if (saatIni.notifikasiStatusBerhasil == null) return
        _keadaan.value = saatIni.copy(notifikasiStatusBerhasil = null)
    }

    /**
     * Memperbarui satu baris pesanan saat detail berhasil dimuat atau status berhasil diubah,
     * sehingga layar Riwayat langsung menampilkan status (dan total) terbaru tanpa perlu muat ulang penuh.
     */
    fun perbaruiPesanan(pesananTerbaru: Pesanan) {
        val saatIni = _keadaan.value ?: return
        val daftarBaru = saatIni.daftarPesanan.map { lama ->
            if (lama.id == pesananTerbaru.id) {
                pesananTerbaru.copy(
                    dibuatPada = pesananTerbaru.dibuatPada ?: lama.dibuatPada,
                    daftarItem = pesananTerbaru.daftarItem ?: lama.daftarItem,
                    totalRupiah = pesananTerbaru.totalRupiah ?: lama.totalRupiah
                )
            } else {
                lama
            }
        }
        _keadaan.value = saatIni.copy(daftarPesanan = daftarBaru)
    }
}
