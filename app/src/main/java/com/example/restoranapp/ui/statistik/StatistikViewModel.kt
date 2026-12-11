package com.example.restoranapp.ui.statistik

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.data.model.StatusPesanan
import com.example.restoranapp.data.repositori.HasilApi
import com.example.restoranapp.data.repositori.RepositoriPesanan
import com.example.restoranapp.util.PengolahWaktuWib
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class StatistikViewModel(
    private val repositoriPesanan: RepositoriPesanan = RepositoriPesanan(),
    private val penyediaTanggalHariIni: () -> String = { PengolahWaktuWib.tanggalHariIniWib() }
) : ViewModel() {

    private val _keadaan = MutableLiveData(buatKeadaanAwal())
    val keadaan: LiveData<KeadaanStatistik> = _keadaan

    private var pekerjaanMuat: Job? = null

    init {
        muatStatistik()
    }

    private fun buatKeadaanAwal(): KeadaanStatistik {
        val hariIni = penyediaTanggalHariIni()
        return KeadaanStatistik(
            pilihanPeriode = PilihanPeriode.HARI_INI,
            tanggalAwalWib = hariIni,
            tanggalAkhirWib = hariIni
        )
    }

    fun pilihHariIni() {
        val hariIni = penyediaTanggalHariIni()
        aturPeriodeDanMuat(PilihanPeriode.HARI_INI, hariIni, hariIni)
    }

    fun pilihKemarin() {
        val kemarin = PengolahWaktuWib.geserTanggalWib(penyediaTanggalHariIni(), -1)
        aturPeriodeDanMuat(PilihanPeriode.KEMARIN, kemarin, kemarin)
    }

    fun pilihTujuhHari() {
        val hariIni = penyediaTanggalHariIni()
        val tujuhHariLalu = PengolahWaktuWib.geserTanggalWib(hariIni, -6)
        aturPeriodeDanMuat(PilihanPeriode.TUJUH_HARI, tujuhHariLalu, hariIni)
    }

    fun pilihTanggalWib(tanggalWib: String) {
        aturPeriodeDanMuat(PilihanPeriode.TANGGAL_PILIHAN, tanggalWib, tanggalWib)
    }

    fun muatUlang() {
        muatStatistik()
    }

    private fun aturPeriodeDanMuat(
        pilihan: PilihanPeriode,
        tanggalAwalWib: String,
        tanggalAkhirWib: String
    ) {
        val saatIni = _keadaan.value ?: buatKeadaanAwal()
        val periodeBerubah = saatIni.tanggalAwalWib != tanggalAwalWib ||
            saatIni.tanggalAkhirWib != tanggalAkhirWib
        _keadaan.value = saatIni.copy(
            pilihanPeriode = pilihan,
            tanggalAwalWib = tanggalAwalWib,
            tanggalAkhirWib = tanggalAkhirWib,
            ringkasan = if (periodeBerubah) null else saatIni.ringkasan,
            sudahPernahDimuat = if (periodeBerubah) false else saatIni.sudahPernahDimuat
        )
        muatStatistik()
    }

    private fun muatStatistik() {
        pekerjaanMuat?.cancel()
        val saatIni = _keadaan.value ?: buatKeadaanAwal()
        val tanggalAwalWib = saatIni.tanggalAwalWib
        val tanggalAkhirWib = saatIni.tanggalAkhirWib

        _keadaan.value = saatIni.copy(
            sedangMemuat = true,
            progresDetailSelesai = 0,
            progresDetailTotal = 0,
            pesanKesalahan = null
        )

        pekerjaanMuat = viewModelScope.launch {
            val hasilDaftar = ambilSemuaHalamanPesanan(tanggalAwalWib, tanggalAkhirWib)
            when (hasilDaftar) {
                is HasilApi.Gagal -> {
                    val terbaru = _keadaan.value ?: saatIni
                    _keadaan.value = terbaru.copy(
                        sedangMemuat = false,
                        progresDetailSelesai = 0,
                        progresDetailTotal = 0,
                        pesanKesalahan = hasilDaftar.pesan
                    )
                }
                is HasilApi.Berhasil -> {
                    val pesananTersaring = PenghitungStatistik.saringPesananDalamRentangWib(
                        daftarPesanan = hasilDaftar.data,
                        tanggalAwalWib = tanggalAwalWib,
                        tanggalAkhirWib = tanggalAkhirWib
                    )

                    val perluDetail = pesananTersaring.filter { pesanan ->
                        pesanan.statusPesanan != StatusPesanan.DIBATALKAN &&
                            (pesanan.totalRupiah == null || pesanan.daftarItem == null)
                    }

                    val (detailPerId, jumlahGagal) = ambilDetailSecaraTerkendali(perluDetail)
                    val ringkasan = PenghitungStatistik.hitung(
                        tanggalAwalWib = tanggalAwalWib,
                        tanggalAkhirWib = tanggalAkhirWib,
                        daftarPesananTersaring = pesananTersaring,
                        detailPerId = detailPerId,
                        jumlahDetailGagal = jumlahGagal
                    )

                    val terbaru = _keadaan.value ?: saatIni
                    _keadaan.value = terbaru.copy(
                        sedangMemuat = false,
                        progresDetailSelesai = perluDetail.size,
                        progresDetailTotal = perluDetail.size,
                        sudahPernahDimuat = true,
                        ringkasan = ringkasan,
                        pesanKesalahan = null
                    )
                }
            }
        }
    }

    /**
     * Menelusuri seluruh halaman daftar pesanan sampai `idHalamanBerikutnya` bernilai null.
     * Parameter `tanggal_awal` dimundurkan 1 hari untuk menangkap pesanan 00:00..06:59 WIB
     * yang jatuh pada tanggal sebelumnya dalam zona waktu UTC.
     */
    private suspend fun ambilSemuaHalamanPesanan(
        tanggalAwalWib: String,
        tanggalAkhirWib: String
    ): HasilApi<List<Pesanan>> {
        val tanggalAwalApi = PengolahWaktuWib.tanggalAwalUntukQueryApi(tanggalAwalWib)
        val terkumpul = mutableListOf<Pesanan>()
        val kursorSudahDipakai = hashSetOf<Long>()
        var idSebelum: Long? = null
        var kodeHttpTerakhir = 200

        repeat(BATAS_MAKSIMAL_HALAMAN) {
            when (
                val hasil = repositoriPesanan.ambilDaftarPesanan(
                    idSebelum = idSebelum,
                    tanggalAwal = tanggalAwalApi,
                    tanggalAkhir = tanggalAkhirWib
                )
            ) {
                is HasilApi.Gagal -> return hasil
                is HasilApi.Berhasil -> {
                    kodeHttpTerakhir = hasil.kodeHttp
                    terkumpul.addAll(hasil.data.daftarPesanan)
                    val berikutnya = hasil.data.idHalamanBerikutnya
                    if (berikutnya == null || !kursorSudahDipakai.add(berikutnya)) {
                        return HasilApi.Berhasil(terkumpul, kodeHttpTerakhir)
                    }
                    idSebelum = berikutnya
                }
            }
        }

        return HasilApi.Berhasil(terkumpul, kodeHttpTerakhir)
    }

    /**
     * Mengambil detail pesanan satu per satu dengan batas konkurensi agar tidak membebani server,
     * sambil melaporkan kemajuan ke UI.
     */
    private suspend fun ambilDetailSecaraTerkendali(
        daftarPerluDetail: List<Pesanan>
    ): Pair<Map<Long, Pesanan>, Int> {
        if (daftarPerluDetail.isEmpty()) return emptyMap<Long, Pesanan>() to 0

        val total = daftarPerluDetail.size
        perbaruiProgresDetail(0, total)

        val semafor = Semaphore(KONKURENSI_DETAIL_MAKSIMAL)
        val selesai = AtomicInteger(0)

        val daftarHasil = coroutineScope {
            daftarPerluDetail.map { pesanan ->
                async {
                    semafor.withPermit {
                        val hasil = repositoriPesanan.ambilDetailPesanan(pesanan.id)
                        val tercapai = selesai.incrementAndGet()
                        perbaruiProgresDetail(tercapai, total)
                        pesanan.id to hasil
                    }
                }
            }.awaitAll()
        }

        val detailBerhasil = linkedMapOf<Long, Pesanan>()
        var jumlahGagal = 0
        for ((id, hasil) in daftarHasil) {
            when (hasil) {
                is HasilApi.Berhasil -> detailBerhasil[id] = hasil.data
                is HasilApi.Gagal -> jumlahGagal++
            }
        }
        return detailBerhasil to jumlahGagal
    }

    private fun perbaruiProgresDetail(selesai: Int, total: Int) {
        val saatIni = _keadaan.value ?: return
        _keadaan.value = saatIni.copy(
            progresDetailSelesai = selesai,
            progresDetailTotal = total
        )
    }

    private companion object {
        const val BATAS_MAKSIMAL_HALAMAN = 100
        const val KONKURENSI_DETAIL_MAKSIMAL = 5
    }
}
