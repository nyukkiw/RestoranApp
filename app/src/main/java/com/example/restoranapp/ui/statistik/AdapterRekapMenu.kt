package com.example.restoranapp.ui.statistik

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.restoranapp.R
import com.example.restoranapp.databinding.ItemRekapMenuBinding
import com.example.restoranapp.util.formatRupiah

class AdapterRekapMenu :
    ListAdapter<RekapMenuTerjual, AdapterRekapMenu.PemegangRekapMenu>(PembandingRekapMenu) {

    override fun onCreateViewHolder(induk: ViewGroup, jenisTampilan: Int): PemegangRekapMenu {
        val tampilan = ItemRekapMenuBinding.inflate(
            LayoutInflater.from(induk.context),
            induk,
            false
        )
        return PemegangRekapMenu(tampilan)
    }

    override fun onBindViewHolder(pemegang: PemegangRekapMenu, posisi: Int) {
        pemegang.tampilkan(getItem(posisi), posisi + 1)
    }

    class PemegangRekapMenu(
        private val tampilan: ItemRekapMenuBinding
    ) : RecyclerView.ViewHolder(tampilan.root) {

        /** Menampilkan peringkat, nama dan kode makanan, total porsi terjual, serta total pendapatan satu menu. */
        fun tampilkan(item: RekapMenuTerjual, peringkat: Int) {
            val konteks = tampilan.root.context
            tampilan.teksPeringkatMenu.text = "$peringkat."
            tampilan.teksNamaRekapMenu.text = item.namaMakanan
            tampilan.teksKodeDanPorsi.text = "${item.kodeMakanan} • ${
                konteks.getString(R.string.format_porsi_terjual, item.totalPorsi)
            }"
            tampilan.teksPendapatanMenu.text = formatRupiah(item.totalPendapatanRupiah)
        }
    }

    private object PembandingRekapMenu : DiffUtil.ItemCallback<RekapMenuTerjual>() {
        override fun areItemsTheSame(lama: RekapMenuTerjual, baru: RekapMenuTerjual) =
            lama.kodeMakanan == baru.kodeMakanan

        override fun areContentsTheSame(lama: RekapMenuTerjual, baru: RekapMenuTerjual) =
            lama == baru
    }
}
