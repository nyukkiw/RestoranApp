package com.example.restoranapp.ui.riwayat

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.restoranapp.R
import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.data.model.StatusPesanan
import com.example.restoranapp.databinding.SheetDetailPesananBinding
import com.example.restoranapp.ui.statistik.PenghitungStatistik
import com.example.restoranapp.util.PengolahWaktuWib
import com.example.restoranapp.util.formatRupiah
import com.example.restoranapp.util.labelStatusPesanan
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Menampilkan detail lengkap satu pesanan (item, subtotal, total, waktu WIB)
 * beserta tombol perubahan status sesuai aturan perpindahan [StatusPesanan].
 */
class LembarDetailPesananFragment : BottomSheetDialogFragment() {

    private val detailViewModel: DetailPesananViewModel by viewModels()
    private val riwayatViewModel: RiwayatViewModel by viewModels({ requireParentFragment() })
    private val adapterItem = AdapterItemPesanan()

    private var tampilanTerikat: SheetDetailPesananBinding? = null
    private val tampilan get() = checkNotNull(tampilanTerikat)

    private val idPesanan: Long
        get() = requireArguments().getLong(KUNCI_ID_PESANAN)

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
            dialog.behavior.skipCollapsed = true
        }
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        tampilanTerikat = SheetDetailPesananBinding.inflate(inflater, container, false)
        return tampilan.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tampilan.teksJudulDetail.text = getString(R.string.judul_detail_pesanan, idPesanan)
        tampilan.daftarItemDetail.layoutManager = LinearLayoutManager(requireContext())
        tampilan.daftarItemDetail.adapter = adapterItem

        tampilan.tombolTutup.setOnClickListener { dismiss() }
        tampilan.tombolCobaLagiDetail.setOnClickListener { detailViewModel.muatDetail(idPesanan) }
        tampilan.tombolMuatUlangDetail.setOnClickListener { detailViewModel.muatDetail(idPesanan) }
        tampilan.tombolProsesPesanan.setOnClickListener { konfirmasiUbahStatus(StatusPesanan.DIPROSES) }
        tampilan.tombolSelesaikanPesanan.setOnClickListener { konfirmasiUbahStatus(StatusPesanan.SELESAI) }
        tampilan.tombolBatalkanPesanan.setOnClickListener { konfirmasiUbahStatus(StatusPesanan.DIBATALKAN) }

        detailViewModel.keadaan.observe(viewLifecycleOwner, ::tampilkanKeadaan)
        detailViewModel.muatJikaBelum(idPesanan)
    }

    override fun onDestroyView() {
        tampilanTerikat = null
        super.onDestroyView()
    }

    private fun tampilkanKeadaan(keadaan: KeadaanDetailPesanan) {
        val pesanan = keadaan.pesanan
        tampilan.indikatorMemuatDetail.visibility = tampilkanJika(keadaan.sedangMemuat && pesanan == null)
        tampilan.kontainerDetail.visibility = tampilkanJika(pesanan != null)

        tampilan.bilahKesalahanDetail.visibility = tampilkanJika(keadaan.pesanKesalahan != null)
        tampilan.teksKesalahanDetail.text = keadaan.pesanKesalahan

        if (pesanan != null) {
            riwayatViewModel.perbaruiPesanan(pesanan)
            tampilkanDetailPesanan(pesanan, keadaan)
        }
    }

    /** Menampilkan identitas pesanan, rincian item, total rupiah, serta tombol perubahan status yang sah. */
    private fun tampilkanDetailPesanan(pesanan: Pesanan, keadaan: KeadaanDetailPesanan) {
        tampilan.teksJudulDetail.text = getString(R.string.judul_detail_pesanan, pesanan.id)
        tampilan.teksMejaDetail.text = getString(R.string.format_nomor_meja, pesanan.nomorMeja)
        tampilan.teksWaktuDetail.text = PengolahWaktuWib.formatTampilanWib(pesanan.dibuatPada)
        terapkanLencanaStatus(tampilan.teksStatusDetail, pesanan.statusPesanan, pesanan.status)

        val daftarItem = pesanan.daftarItem.orEmpty()
        adapterItem.submitList(daftarItem)
        tampilan.daftarItemDetail.visibility = tampilkanJika(daftarItem.isNotEmpty())
        tampilan.teksItemKosong.visibility = tampilkanJika(daftarItem.isEmpty())

        val total = PenghitungStatistik.hitungTotalPesanan(pesanan)
        tampilan.teksTotalDetail.text = total?.let(::formatRupiah) ?: "-"

        tampilan.indikatorUbahStatus.visibility = tampilkanJika(keadaan.sedangMengubahStatus)
        tampilan.bilahKesalahanStatus.visibility = tampilkanJika(keadaan.pesanKesalahanStatus != null)
        tampilan.teksKesalahanStatus.text = keadaan.pesanKesalahanStatus

        val statusBerhasil = keadaan.statusBaruBerhasil
        tampilan.teksBerhasilStatus.visibility = tampilkanJika(statusBerhasil != null)
        if (statusBerhasil != null) {
            tampilan.teksBerhasilStatus.text = getString(
                R.string.pesan_status_berhasil_diubah,
                labelStatusPesanan(statusBerhasil)
            )
        }

        val tujuanBoleh = pesanan.statusPesanan?.statusTujuanYangBoleh().orEmpty()
        val tombolAktif = !keadaan.sedangMengubahStatus && !keadaan.sedangMemuat

        tampilan.tombolProsesPesanan.visibility = tampilkanJika(StatusPesanan.DIPROSES in tujuanBoleh)
        tampilan.tombolSelesaikanPesanan.visibility = tampilkanJika(StatusPesanan.SELESAI in tujuanBoleh)
        tampilan.tombolBatalkanPesanan.visibility = tampilkanJika(StatusPesanan.DIBATALKAN in tujuanBoleh)
        tampilan.teksStatusFinal.visibility = tampilkanJika(tujuanBoleh.isEmpty())

        tampilan.tombolProsesPesanan.isEnabled = tombolAktif
        tampilan.tombolSelesaikanPesanan.isEnabled = tombolAktif
        tampilan.tombolBatalkanPesanan.isEnabled = tombolAktif
    }

    /** Menampilkan dialog konfirmasi sebelum mengirim permintaan perubahan status ke DetailPesananViewModel. */
    private fun konfirmasiUbahStatus(statusBaru: StatusPesanan) {
        val pesan = if (statusBaru == StatusPesanan.DIBATALKAN) {
            getString(R.string.pesan_konfirmasi_batalkan, idPesanan)
        } else {
            getString(R.string.pesan_konfirmasi_ubah_status, idPesanan, labelStatusPesanan(statusBaru))
        }
        val teksTombolYa = if (statusBaru == StatusPesanan.DIBATALKAN) {
            R.string.tombol_ya_batalkan
        } else {
            R.string.tombol_ya_ubah
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.judul_konfirmasi_ubah_status)
            .setMessage(pesan)
            .setNegativeButton(R.string.tombol_batal, null)
            .setPositiveButton(teksTombolYa) { _, _ ->
                detailViewModel.ubahStatus(statusBaru)
            }
            .show()
    }

    private fun tampilkanJika(kondisi: Boolean): Int = if (kondisi) View.VISIBLE else View.GONE

    companion object {
        const val TAG = "LembarDetailPesanan"
        private const val KUNCI_ID_PESANAN = "id_pesanan"

        fun buat(idPesanan: Long): LembarDetailPesananFragment =
            LembarDetailPesananFragment().apply {
                arguments = Bundle().apply {
                    putLong(KUNCI_ID_PESANAN, idPesanan)
                }
            }
    }
}
