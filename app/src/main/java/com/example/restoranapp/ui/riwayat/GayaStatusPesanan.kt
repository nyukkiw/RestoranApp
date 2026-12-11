package com.example.restoranapp.ui.riwayat

import android.content.res.ColorStateList
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import com.example.restoranapp.R
import com.example.restoranapp.data.model.StatusPesanan
import com.example.restoranapp.util.labelStatusPesanan

/** Memberi teks, warna latar, dan warna huruf lencana status pesanan secara seragam. */
fun terapkanLencanaStatus(tampilan: TextView, status: StatusPesanan?, nilaiMentah: String? = null) {
    val konteks = tampilan.context
    val (warnaLatar, warnaTeks) = when (status) {
        StatusPesanan.BARU -> R.color.status_baru_latar to R.color.status_baru_teks
        StatusPesanan.DIPROSES -> R.color.status_diproses_latar to R.color.status_diproses_teks
        StatusPesanan.SELESAI -> R.color.status_selesai_latar to R.color.status_selesai_teks
        StatusPesanan.DIBATALKAN -> R.color.status_dibatalkan_latar to R.color.status_dibatalkan_teks
        null -> R.color.status_lain_latar to R.color.status_lain_teks
    }

    tampilan.text = labelStatusPesanan(status, nilaiMentah)
    tampilan.setTextColor(ContextCompat.getColor(konteks, warnaTeks))
    ViewCompat.setBackgroundTintList(
        tampilan,
        ColorStateList.valueOf(ContextCompat.getColor(konteks, warnaLatar))
    )
}
