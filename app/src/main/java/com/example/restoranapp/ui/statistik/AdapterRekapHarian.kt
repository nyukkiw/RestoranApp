package com.example.restoranapp.ui.statistik

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.restoranapp.R
import com.example.restoranapp.databinding.ItemRekapHarianBinding
import com.example.restoranapp.util.PengolahWaktuWib
import com.example.restoranapp.util.formatRupiah

class AdapterRekapHarian :
    ListAdapter<RekapHarianWib, AdapterRekapHarian.PemegangRekapHarian>(PembandingRekapHarian) {

    override fun onCreateViewHolder(induk: ViewGroup, jenisTampilan: Int): PemegangRekapHarian {
        val tampilan = ItemRekapHarianBinding.inflate(
            LayoutInflater.from(induk.context),
            induk,
            false
        )
        return PemegangRekapHarian(tampilan)
    }

    override fun onBindViewHolder(pemegang: PemegangRekapHarian, posisi: Int) {
        pemegang.tampilkan(getItem(posisi))
    }

    class PemegangRekapHarian(
        private val tampilan: ItemRekapHarianBinding
    ) : RecyclerView.ViewHolder(tampilan.root) {

        fun tampilkan(item: RekapHarianWib) {
            val konteks = tampilan.root.context
            tampilan.teksTanggalHarian.text = PengolahWaktuWib.formatTanggalTampilan(item.tanggalWib)
            tampilan.teksRingkasHarian.text = konteks.getString(
                R.string.format_ringkas_harian,
                item.totalPesanan,
                item.jumlahSelesai,
                item.jumlahDibatalkan
            )
            tampilan.teksPendapatanHarian.text = formatRupiah(item.pendapatanSelesaiRupiah)
        }
    }

    private object PembandingRekapHarian : DiffUtil.ItemCallback<RekapHarianWib>() {
        override fun areItemsTheSame(lama: RekapHarianWib, baru: RekapHarianWib) =
            lama.tanggalWib == baru.tanggalWib

        override fun areContentsTheSame(lama: RekapHarianWib, baru: RekapHarianWib) =
            lama == baru
    }
}
