package com.example.restoranapp.ui.riwayat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.restoranapp.R
import com.example.restoranapp.data.model.ItemPesanan
import com.example.restoranapp.databinding.ItemDetailPesananBinding
import com.example.restoranapp.util.formatRupiah

class AdapterItemPesanan :
    ListAdapter<ItemPesanan, AdapterItemPesanan.PemegangItem>(PembandingItem) {

    override fun onCreateViewHolder(induk: ViewGroup, jenisTampilan: Int): PemegangItem {
        val tampilan = ItemDetailPesananBinding.inflate(
            LayoutInflater.from(induk.context),
            induk,
            false
        )
        return PemegangItem(tampilan)
    }

    override fun onBindViewHolder(pemegang: PemegangItem, posisi: Int) {
        pemegang.tampilkan(getItem(posisi))
    }

    class PemegangItem(
        private val tampilan: ItemDetailPesananBinding
    ) : RecyclerView.ViewHolder(tampilan.root) {

        /** Menampilkan nama makanan, rincian jumlah porsi × harga satuan, dan subtotal rupiah satu item. */
        fun tampilkan(item: ItemPesanan) {
            val konteks = tampilan.root.context
            tampilan.teksNamaItem.text = item.namaMakanan?.takeIf { it.isNotBlank() } ?: item.kodeMakanan
            tampilan.teksRincianItem.text = if (item.hargaSatuanRupiah != null) {
                konteks.getString(
                    R.string.format_rincian_porsi,
                    item.jumlahPorsi,
                    formatRupiah(item.hargaSatuanRupiah)
                )
            } else {
                konteks.getString(R.string.format_rincian_porsi_tanpa_harga, item.jumlahPorsi)
            }

            val subtotal = item.subtotalRupiah
                ?: item.hargaSatuanRupiah?.let { it * item.jumlahPorsi }
            tampilan.teksSubtotalItem.text = subtotal?.let(::formatRupiah) ?: "-"
        }
    }

    private object PembandingItem : DiffUtil.ItemCallback<ItemPesanan>() {
        override fun areItemsTheSame(lama: ItemPesanan, baru: ItemPesanan) =
            lama.kodeMakanan == baru.kodeMakanan

        override fun areContentsTheSame(lama: ItemPesanan, baru: ItemPesanan) = lama == baru
    }
}
