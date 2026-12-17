package com.example.restoranapp.ui.riwayat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.restoranapp.R
import com.example.restoranapp.data.model.Pesanan
import com.example.restoranapp.data.model.StatusPesanan
import com.example.restoranapp.databinding.ItemPesananBinding
import com.example.restoranapp.util.PengolahWaktuWib
import com.example.restoranapp.util.formatRupiah

class AdapterRiwayat(
    private val ketikaPesananDiklik: (Pesanan) -> Unit,
    private val ketikaUbahStatusDiklik: (Pesanan, StatusPesanan) -> Unit
) : ListAdapter<ItemRiwayat, AdapterRiwayat.PemegangPesanan>(PembandingItemRiwayat) {

    override fun onCreateViewHolder(induk: ViewGroup, jenisTampilan: Int): PemegangPesanan {
        val tampilan = ItemPesananBinding.inflate(LayoutInflater.from(induk.context), induk, false)
        return PemegangPesanan(tampilan, ketikaPesananDiklik, ketikaUbahStatusDiklik)
    }

    override fun onBindViewHolder(pemegang: PemegangPesanan, posisi: Int) {
        pemegang.tampilkan(getItem(posisi))
    }

    class PemegangPesanan(
        private val tampilan: ItemPesananBinding,
        private val ketikaPesananDiklik: (Pesanan) -> Unit,
        private val ketikaUbahStatusDiklik: (Pesanan, StatusPesanan) -> Unit
    ) : RecyclerView.ViewHolder(tampilan.root) {

        /** Menampilkan nomor meja, ID pesanan, waktu WIB, lencana status, dan tombol aksi cepat ubah status. */
        fun tampilkan(item: ItemRiwayat) {
            val pesanan = item.pesanan
            val konteks = tampilan.root.context
            tampilan.teksNomorMeja.text = konteks.getString(R.string.format_nomor_meja, pesanan.nomorMeja)
            tampilan.teksIdPesanan.text = konteks.getString(R.string.format_id_pesanan, pesanan.id)
            tampilan.teksWaktuPesanan.text = PengolahWaktuWib.formatTampilanWib(pesanan.dibuatPada)
            terapkanLencanaStatus(tampilan.teksStatusPesanan, pesanan.statusPesanan, pesanan.status)

            // Daftar pesanan dari API tidak memuat total; tampilkan total hanya jika sudah pernah dimuat dari detail.
            tampilan.teksInfoTambahan.text = pesanan.totalRupiah?.let(::formatRupiah)
                ?: konteks.getString(R.string.petunjuk_lihat_detail)

            tampilan.root.setOnClickListener { ketikaPesananDiklik(pesanan) }
            tampilkanAksiStatus(pesanan, item.sedangUbahStatus)
        }

        private fun tampilkanAksiStatus(pesanan: Pesanan, sedangUbahStatus: Boolean) {
            val tujuanBoleh = pesanan.statusPesanan?.statusTujuanYangBoleh().orEmpty()
            val adaAksi = tujuanBoleh.isNotEmpty()
            tampilan.kontainerAksiStatus.visibility = tampilkanJika(adaAksi)
            if (!adaAksi) return

            val bisaProses = StatusPesanan.DIPROSES in tujuanBoleh
            val bisaSelesai = StatusPesanan.SELESAI in tujuanBoleh
            val bisaBatal = StatusPesanan.DIBATALKAN in tujuanBoleh
            val tombolAktif = !sedangUbahStatus

            tampilan.tombolProsesCepat.visibility = tampilkanJika(bisaProses)
            tampilan.tombolSelesaikanCepat.visibility = tampilkanJika(bisaSelesai)
            tampilan.tombolBatalkanCepat.visibility = tampilkanJika(bisaBatal)
            tampilan.indikatorUbahStatusItem.visibility = tampilkanJika(sedangUbahStatus)

            tampilan.tombolProsesCepat.isEnabled = tombolAktif
            tampilan.tombolSelesaikanCepat.isEnabled = tombolAktif
            tampilan.tombolBatalkanCepat.isEnabled = tombolAktif

            tampilan.tombolProsesCepat.setOnClickListener {
                ketikaUbahStatusDiklik(pesanan, StatusPesanan.DIPROSES)
            }
            tampilan.tombolSelesaikanCepat.setOnClickListener {
                ketikaUbahStatusDiklik(pesanan, StatusPesanan.SELESAI)
            }
            tampilan.tombolBatalkanCepat.setOnClickListener {
                ketikaUbahStatusDiklik(pesanan, StatusPesanan.DIBATALKAN)
            }
        }

        private fun tampilkanJika(kondisi: Boolean): Int = if (kondisi) View.VISIBLE else View.GONE
    }

    private object PembandingItemRiwayat : DiffUtil.ItemCallback<ItemRiwayat>() {
        override fun areItemsTheSame(lama: ItemRiwayat, baru: ItemRiwayat) =
            lama.pesanan.id == baru.pesanan.id

        override fun areContentsTheSame(lama: ItemRiwayat, baru: ItemRiwayat) = lama == baru
    }
}
