package com.example.restoranapp.ui.menu

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.restoranapp.data.model.Makanan
import com.example.restoranapp.databinding.ItemMakananBinding
import com.example.restoranapp.util.formatRupiah

class AdapterMenu : ListAdapter<Makanan, AdapterMenu.PemegangMakanan>(PembandingMakanan) {

    override fun onCreateViewHolder(induk: ViewGroup, jenisTampilan: Int): PemegangMakanan {
        val tampilan = ItemMakananBinding.inflate(LayoutInflater.from(induk.context), induk, false)
        return PemegangMakanan(tampilan)
    }

    override fun onBindViewHolder(pemegang: PemegangMakanan, posisi: Int) {
        pemegang.tampilkan(getItem(posisi))
    }

    class PemegangMakanan(private val tampilan: ItemMakananBinding) : RecyclerView.ViewHolder(tampilan.root) {

        fun tampilkan(makanan: Makanan) {
            tampilan.teksNamaMakanan.text = makanan.namaMakanan
            tampilan.teksKodeMakanan.text = makanan.kodeMakanan
            tampilan.teksHargaMakanan.text = formatRupiah(makanan.hargaRupiah)
        }
    }

    private object PembandingMakanan : DiffUtil.ItemCallback<Makanan>() {
        override fun areItemsTheSame(lama: Makanan, baru: Makanan) = lama.kodeMakanan == baru.kodeMakanan
        override fun areContentsTheSame(lama: Makanan, baru: Makanan) = lama == baru
    }
}
