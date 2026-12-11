package com.example.restoranapp.ui.riwayat

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.restoranapp.R
import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.data.model.StatusPesanan
import com.example.restoranapp.databinding.FragmentLayarRiwayatBinding
import com.example.restoranapp.util.labelStatusPesanan

/** Menampilkan daftar riwayat pesanan berhalaman, filter status, dan membuka detail pesanan. */
class LayarRiwayatFragment : Fragment(R.layout.fragment_layar_riwayat) {

    private val viewModel: RiwayatViewModel by viewModels()
    private val adapterRiwayat = AdapterRiwayat(::bukaDetailPesanan)

    private var tampilanTerikat: FragmentLayarRiwayatBinding? = null
    private val tampilan get() = checkNotNull(tampilanTerikat)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tampilanTerikat = FragmentLayarRiwayatBinding.bind(view)

        val pengaturTataLetak = LinearLayoutManager(requireContext())
        tampilan.daftarRiwayat.layoutManager = pengaturTataLetak
        tampilan.daftarRiwayat.adapter = adapterRiwayat
        tampilan.daftarRiwayat.addOnScrollListener(buatPendengarGulir(pengaturTataLetak))

        tampilan.tombolMuatUlang.setOnClickListener { viewModel.muatDaftarAwal() }
        tampilan.tombolCobaLagi.setOnClickListener { viewModel.muatDaftarAwal() }
        tampilan.tombolMuatLebihBanyak.setOnClickListener { viewModel.muatHalamanBerikutnya() }

        siapkanFilterStatus()
        viewModel.keadaan.observe(viewLifecycleOwner, ::tampilkanKeadaan)
    }

    override fun onDestroyView() {
        tampilanTerikat = null
        super.onDestroyView()
    }

    private fun siapkanFilterStatus() {
        tampilan.grupFilterStatus.setOnCheckedStateChangeListener { _, daftarIdTerpilih ->
            val idTerpilih = daftarIdTerpilih.firstOrNull() ?: R.id.chip_semua
            val status = when (idTerpilih) {
                R.id.chip_baru -> StatusPesanan.BARU
                R.id.chip_diproses -> StatusPesanan.DIPROSES
                R.id.chip_selesai -> StatusPesanan.SELESAI
                R.id.chip_dibatalkan -> StatusPesanan.DIBATALKAN
                else -> null
            }
            viewModel.pilihFilterStatus(status)
        }
    }

    private fun buatPendengarGulir(pengaturTataLetak: LinearLayoutManager) =
        object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val keadaanSaatIni = viewModel.keadaan.value ?: return
                if (keadaanSaatIni.pesanKesalahanMuatLagi != null) return
                val totalItem = pengaturTataLetak.itemCount
                val posisiTerakhir = pengaturTataLetak.findLastVisibleItemPosition()
                if (totalItem > 0 && posisiTerakhir >= totalItem - AMBANG_MUAT_BERIKUTNYA) {
                    viewModel.muatHalamanBerikutnya()
                }
            }
        }

    private fun bukaDetailPesanan(pesanan: Pesanan) {
        if (childFragmentManager.findFragmentByTag(LembarDetailPesananFragment.TAG) != null) return
        LembarDetailPesananFragment.buat(pesanan.id)
            .show(childFragmentManager, LembarDetailPesananFragment.TAG)
    }

    private fun tampilkanKeadaan(keadaan: KeadaanRiwayat) {
        val adaDataMentah = keadaan.daftarPesanan.isNotEmpty()
        val daftarTampil = keadaan.daftarTampil
        val adaDataTampil = daftarTampil.isNotEmpty()

        adapterRiwayat.submitList(daftarTampil)
        tampilan.tombolMuatUlang.isEnabled = !keadaan.sedangMemuat
        tampilan.indikatorPemuatan.visibility = tampilkanJika(keadaan.sedangMemuat && !adaDataMentah)
        tampilan.daftarRiwayat.visibility = tampilkanJika(adaDataTampil)

        tampilkanKeadaanKosong(keadaan, adaDataTampil)
        tampilkanBilahKesalahan(keadaan.pesanKesalahan, adaDataMentah)
        tampilkanFooterPaginasi(keadaan)
    }

    private fun tampilkanKeadaanKosong(keadaan: KeadaanRiwayat, adaDataTampil: Boolean) {
        val kosong = keadaan.sudahPernahDimuat && !adaDataTampil && !keadaan.sedangMemuat
        tampilan.teksRiwayatKosong.visibility = tampilkanJika(kosong)
        if (!kosong) return

        val filter = keadaan.filterStatus
        tampilan.teksRiwayatKosong.text = if (filter != null && keadaan.daftarPesanan.isNotEmpty()) {
            getString(R.string.pesan_filter_riwayat_kosong, labelStatusPesanan(filter))
        } else {
            getString(R.string.pesan_riwayat_kosong)
        }
    }

    private fun tampilkanBilahKesalahan(pesanKesalahan: String?, adaDataLama: Boolean) {
        tampilan.bilahKesalahan.visibility = tampilkanJika(pesanKesalahan != null)
        if (pesanKesalahan == null) return

        tampilan.teksPesanKesalahan.text = if (adaDataLama) {
            getString(R.string.pesan_menampilkan_data_terakhir, pesanKesalahan)
        } else {
            pesanKesalahan
        }
    }

    private fun tampilkanFooterPaginasi(keadaan: KeadaanRiwayat) {
        val masihAdaHalaman = keadaan.idHalamanBerikutnya != null
        val tampilkanFooter = masihAdaHalaman && keadaan.daftarPesanan.isNotEmpty()
        tampilan.kontainerPaginasi.visibility = tampilkanJika(tampilkanFooter)
        if (!tampilkanFooter) return

        val adaKesalahan = keadaan.pesanKesalahanMuatLagi != null
        tampilan.teksKesalahanMuatLagi.visibility = tampilkanJika(adaKesalahan)
        tampilan.teksKesalahanMuatLagi.text = keadaan.pesanKesalahanMuatLagi

        tampilan.indikatorMuatLagi.visibility = tampilkanJika(keadaan.sedangMemuatBerikutnya)
        tampilan.tombolMuatLebihBanyak.visibility = tampilkanJika(!keadaan.sedangMemuatBerikutnya)
        tampilan.tombolMuatLebihBanyak.setText(
            if (adaKesalahan) R.string.tombol_coba_lagi else R.string.tombol_muat_lebih_banyak
        )
    }

    private fun tampilkanJika(kondisi: Boolean): Int = if (kondisi) View.VISIBLE else View.GONE

    private companion object {
        const val AMBANG_MUAT_BERIKUTNYA = 5
    }
}
