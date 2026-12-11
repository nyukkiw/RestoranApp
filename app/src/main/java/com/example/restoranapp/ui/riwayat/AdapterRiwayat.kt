package com.example.restoranapp.ui.riwayat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.restoranapp.R
import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.databinding.ItemPesananBinding
import com.example.restoranapp.util.PengolahWaktuWib
import com.example.restoranapp.util.formatRupiah

class AdapterRiwayat(
    private val ketikaPesananDiklik: (Pesanan) -> Unit
) : ListAdapter<Pesanan, AdapterRiwayat.PemegangPesanan>(PembandingPesanan) {

    override fun onCreateViewHolder(induk: ViewGroup, jenisTampilan: Int): PemegangPesanan {
        val tampilan = ItemPesananBinding.inflate(LayoutInflater.from(induk.context), induk, false)
        return PemegangPesanan(tampilan, ketikaPesananDiklik)
    }

    override fun onBindViewHolder(pemegang: PemegangPesanan, posisi: Int) {
        pemegang.tampilkan(getItem(posisi))
    }

    class PemegangPesanan(
        private val tampilan: ItemPesananBinding,
        private val ketikaPesananDiklik: (Pesanan) -> Unit
    ) : RecyclerView.ViewHolder(tampilan.root) {

        fun tampilkan(pesanan: Pesanan) {
            val konteks = tampilan.root.context
            tampilan.teksNomorMeja.text = konteks.getString(R.string.format_nomor_meja, pesanan.nomorMeja)
            tampilan.teksIdPesanan.text = konteks.getString(R.string.format_id_pesanan, pesanan.id)
            tampilan.teksWaktuPesanan.text = PengolahWaktuWib.formatTampilanWib(pesanan.dibuatPada)
            terapkanLencanaStatus(tampilan.teksStatusPesanan, pesanan.statusPesanan, pesanan.status)

            // Daftar pesanan dari API tidak memuat total; tampilkan total hanya jika sudah pernah dimuat dari detail.
            tampilan.teksInfoTambahan.text = pesanan.totalRupiah?.let(::formatRupiah)
                ?: konteks.getString(R.string.petunjuk_lihat_detail)

            tampilan.root.setOnClickListener { ketikaPesananDiklik(pesanan) }
        }
    }

    private object PembandingPesanan : DiffUtil.ItemCallback<Pesanan>() {
        override fun areItemsTheSame(lama: Pesanan, baru: Pesanan) = lama.id == baru.id
        override fun areContentsTheSame(lama: Pesanan, baru: Pesanan) = lama == baru
    }
}
