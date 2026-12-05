package com.example.restoranapp.ui.pesananbaru

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.restoranapp.R
import com.example.restoranapp.databinding.FragmentLayarPesananBaruBinding
import com.example.restoranapp.util.formatRupiah

/** Form untuk mencatat pesanan meja: pilih makanan, isi nomor meja dan porsi, lalu kirim ke server. */
class LayarPesananBaruFragment : Fragment(R.layout.fragment_layar_pesanan_baru) {

    // Dipegang oleh activity agar isian dan kunci idempotensi tidak hilang saat pindah tab.
    private val viewModel: PesananBaruViewModel by activityViewModels()

    private val adapterPilihan = AdapterPilihanMakanan(
        ketikaJumlahPorsiBerubah = { kodeMakanan, teks -> viewModel.ubahJumlahPorsi(kodeMakanan, teks) }
    )

    private var tampilanTerikat: FragmentLayarPesananBaruBinding? = null
    private val tampilan get() = checkNotNull(tampilanTerikat)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tampilanTerikat = FragmentLayarPesananBaruBinding.bind(view)

        tampilan.daftarPilihanMakanan.layoutManager = LinearLayoutManager(requireContext())
        tampilan.daftarPilihanMakanan.adapter = adapterPilihan

        tampilan.isianNomorMeja.doAfterTextChanged { viewModel.ubahNomorMeja(it?.toString().orEmpty()) }
        tampilan.tombolKirimPesanan.setOnClickListener { viewModel.kirimPesanan() }
        tampilan.tombolCobaLagiMenu.setOnClickListener { viewModel.muatMenu() }
        tampilan.tombolPesananBaru.setOnClickListener { viewModel.mulaiPesananBaru() }

        viewModel.keadaan.observe(viewLifecycleOwner, ::tampilkanKeadaan)
    }

    override fun onDestroyView() {
        tampilanTerikat = null
        super.onDestroyView()
    }

    private fun tampilkanKeadaan(keadaan: KeadaanPesananBaru) {
        val hasil = keadaan.hasilPesanan
        tampilan.kontainerHasil.visibility = tampilkanJika(hasil != null)
        tampilan.kontainerFormulir.visibility = tampilkanJika(hasil == null)

        if (hasil != null) {
            tampilkanHasilPesanan(hasil)
        } else {
            tampilkanFormulir(keadaan)
        }
    }

    private fun tampilkanFormulir(keadaan: KeadaanPesananBaru) {
        isiNomorMejaBilaBerbeda(keadaan.nomorMejaTeks)
        tampilan.kolomNomorMeja.error = keadaan.pesanNomorMeja
        adapterPilihan.submitList(keadaan.daftarPilihan)

        tampilan.indikatorPemuatanMenu.visibility = tampilkanJika(keadaan.sedangMemuatMenu)
        tampilkanKesalahanMenu(keadaan.pesanKesalahanMenu)
        tampilkanPesan(tampilan.teksKesalahanItem, keadaan.pesanItem)
        tampilkanPesan(tampilan.teksKesalahanKirim, keadaan.pesanKesalahanKirim)

        tampilan.indikatorPengiriman.visibility = tampilkanJika(keadaan.sedangMengirim)
        tampilan.tombolKirimPesanan.isEnabled = !keadaan.sedangMengirim && keadaan.daftarPilihan.isNotEmpty()
        tampilan.tombolKirimPesanan.setText(
            if (keadaan.perluKirimUlang) R.string.tombol_kirim_ulang else R.string.tombol_kirim_pesanan
        )
    }

    private fun tampilkanHasilPesanan(hasil: HasilPesananTercatat) {
        val pesanan = hasil.pesanan
        tampilan.teksHasilId.text = getString(R.string.hasil_id_pesanan, pesanan.id)
        tampilan.teksHasilStatus.text = getString(R.string.hasil_status_pesanan, pesanan.status)
        val teksTotal = pesanan.totalRupiah?.let(::formatRupiah) ?: TANDA_DATA_KOSONG
        tampilan.teksHasilTotal.text = getString(R.string.hasil_total_pesanan, teksTotal)

        tampilan.teksHasilCatatan.text = getString(R.string.catatan_pesanan_sudah_tercatat)
        tampilan.teksHasilCatatan.visibility = tampilkanJika(hasil.sudahTercatatSebelumnya)
    }

    private fun tampilkanKesalahanMenu(pesanKesalahan: String?) {
        tampilan.bilahKesalahanMenu.visibility = tampilkanJika(pesanKesalahan != null)
        tampilan.teksKesalahanMenu.text = pesanKesalahan
    }

    private fun tampilkanPesan(tampilanTeks: TextView, pesan: String?) {
        tampilanTeks.text = pesan
        tampilanTeks.visibility = tampilkanJika(pesan != null)
    }

    /** Hanya mengisi bila berbeda, supaya mengetik tidak menggeser kursor. */
    private fun isiNomorMejaBilaBerbeda(teks: String) {
        if (tampilan.isianNomorMeja.text?.toString() != teks) {
            tampilan.isianNomorMeja.setText(teks)
        }
    }

    private fun tampilkanJika(kondisi: Boolean): Int = if (kondisi) View.VISIBLE else View.GONE

    private companion object {
        const val TANDA_DATA_KOSONG = "-"
    }
}
