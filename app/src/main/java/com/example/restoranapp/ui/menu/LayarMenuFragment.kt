package com.example.restoranapp.ui.menu

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.restoranapp.R
import com.example.restoranapp.databinding.FragmentLayarMenuBinding

/** Menampilkan daftar makanan aktif dari server beserta harganya. */
class LayarMenuFragment : Fragment(R.layout.fragment_layar_menu) {

    private val viewModel: MenuViewModel by viewModels()
    private val adapterMenu = AdapterMenu()

    private var tampilanTerikat: FragmentLayarMenuBinding? = null
    private val tampilan get() = checkNotNull(tampilanTerikat)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tampilanTerikat = FragmentLayarMenuBinding.bind(view)

        tampilan.daftarMenu.layoutManager = LinearLayoutManager(requireContext())
        tampilan.daftarMenu.adapter = adapterMenu
        tampilan.tombolCobaLagi.setOnClickListener { viewModel.muatMenu() }

        viewModel.keadaan.observe(viewLifecycleOwner, ::tampilkanKeadaan)
    }

    override fun onDestroyView() {
        tampilanTerikat = null
        super.onDestroyView()
    }

    private fun tampilkanKeadaan(keadaan: KeadaanMenu) {
        val adaData = keadaan.daftarMakanan.isNotEmpty()
        val menuKosong = keadaan.sudahPernahDimuat && !adaData

        adapterMenu.submitList(keadaan.daftarMakanan)
        tampilan.indikatorPemuatan.visibility = tampilkanJika(keadaan.sedangMemuat && !adaData)
        tampilan.daftarMenu.visibility = tampilkanJika(adaData)
        tampilan.teksMenuKosong.visibility = tampilkanJika(menuKosong)
        tampilkanBilahKesalahan(keadaan.pesanKesalahan, adaData)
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

    private fun tampilkanJika(kondisi: Boolean): Int = if (kondisi) View.VISIBLE else View.GONE
}
