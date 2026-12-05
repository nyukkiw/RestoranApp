package com.example.restoranapp.util

import java.text.NumberFormat
import java.util.Locale

private val formatAngkaIndonesia: NumberFormat =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"))

/** Contoh: 22000 menjadi "Rp22.000". */
fun formatRupiah(nilai: Long): String = "Rp" + formatAngkaIndonesia.format(nilai)
