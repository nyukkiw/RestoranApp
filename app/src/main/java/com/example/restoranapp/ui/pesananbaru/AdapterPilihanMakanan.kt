package com.example.restoranapp.ui.pesananbaru

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.restoranapp.databinding.ItemPilihanMakananBinding
import com.example.restoranapp.util.formatRupiah

class AdapterPilihanMakanan(
    private val ketikaJumlahPorsiBerubah: (kodeMakanan: String, teks: String) -> Unit
) : ListAdapter<PilihanMakanan, AdapterPilihanMakanan.PemegangPilihan>(PembandingPilihan) {

    override fun onCreateViewHolder(induk: ViewGroup, jenisTampilan: Int): PemegangPilihan {
        val tampilan = ItemPilihanMakananBinding.inflate(LayoutInflater.from(induk.context), induk, false)
        return PemegangPilihan(tampilan, ketikaJumlahPorsiBerubah)
    }

    override fun onBindViewHolder(pemegang: PemegangPilihan, posisi: Int) {
        pemegang.tampilkan(getItem(posisi))
    }

    class PemegangPilihan(
        private val tampilan: ItemPilihanMakananBinding,
        private val ketikaJumlahPorsiBerubah: (String, String) -> Unit
    ) : RecyclerView.ViewHolder(tampilan.root) {

        private var pemantauIsian: TextWatcher? = null

        fun tampilkan(pilihan: PilihanMakanan) {
            tampilan.teksNamaMakanan.text = pilihan.makanan.namaMakanan
            tampilan.teksHargaMakanan.text = formatRupiah(pilihan.makanan.hargaRupiah)
            tampilkanIsianTanpaMemicuPemantau(pilihan)
        }

        /** Pemantau dilepas dulu agar mengisi teks dari kode tidak dianggap ketikan pengguna. */
        private fun tampilkanIsianTanpaMemicuPemantau(pilihan: PilihanMakanan) {
            val kolomIsian = tampilan.isianJumlahPorsi
            pemantauIsian?.let(kolomIsian::removeTextChangedListener)

            if (kolomIsian.text?.toString() != pilihan.jumlahPorsiTeks) {
                kolomIsian.setText(pilihan.jumlahPorsiTeks)
            }

            val kodeMakanan = pilihan.makanan.kodeMakanan
            pemantauIsian = object : TextWatcher {
                override fun beforeTextChanged(teks: CharSequence?, mulai: Int, jumlah: Int, sesudah: Int) = Unit
                override fun onTextChanged(teks: CharSequence?, mulai: Int, sebelum: Int, jumlah: Int) = Unit
                override fun afterTextChanged(teks: Editable?) {
                    ketikaJumlahPorsiBerubah(kodeMakanan, teks?.toString().orEmpty())
                }
            }.also(kolomIsian::addTextChangedListener)
        }
    }

    private object PembandingPilihan : DiffUtil.ItemCallback<PilihanMakanan>() {
        override fun areItemsTheSame(lama: PilihanMakanan, baru: PilihanMakanan) =
            lama.makanan.kodeMakanan == baru.makanan.kodeMakanan

        override fun areContentsTheSame(lama: PilihanMakanan, baru: PilihanMakanan) = lama == baru
    }
}
