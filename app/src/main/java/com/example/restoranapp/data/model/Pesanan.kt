package com.example.restoranapp.data.model

import com.google.gson.annotations.SerializedName

// CATATAN: daftar pesanan (GET pesanan.php) hanya berisi id, nomor_meja, status, dan dibuat_pada.
// Total dan item baru ada di detail pesanan (GET pesanan.php?id=) dan respons POST/PATCH,
// jadi field itu nullable. dibuat_pada berformat UTC, contoh "2026-12-04T15:30:56Z".
// Field item mengikuti kode dosen: kode_makanan, nama_makanan, harga_satuan_rupiah, jumlah_porsi, subtotal_rupiah.

data class ItemPesanan(
    @SerializedName("kode_makanan") val kodeMakanan: String,
    @SerializedName("nama_makanan") val namaMakanan: String?,
    @SerializedName("harga_satuan_rupiah") val hargaSatuanRupiah: Long?,
    @SerializedName("jumlah_porsi") val jumlahPorsi: Int,
    @SerializedName("subtotal_rupiah") val subtotalRupiah: Long?
)

data class Pesanan(
    @SerializedName("id") val id: Long,
    @SerializedName("nomor_meja") val nomorMeja: Int,
    @SerializedName("status") val status: String,
    @SerializedName("total_rupiah") val totalRupiah: Long?,
    @SerializedName("dibuat_pada") val dibuatPada: String?,
    @SerializedName("items") val daftarItem: List<ItemPesanan>?
) {
    val statusPesanan: StatusPesanan? get() = StatusPesanan.dariNilaiApi(status)
}

/** Respons untuk satu pesanan: POST, GET ?id=, dan PATCH. */
data class ResponPesanan(
    @SerializedName("data") val pesanan: Pesanan
)

/** Respons daftar pesanan. [idHalamanBerikutnya] bernilai null jika sudah halaman terakhir. */
data class ResponDaftarPesanan(
    @SerializedName("data") val daftarPesanan: List<Pesanan>,
    @SerializedName("sebelum_berikutnya") val idHalamanBerikutnya: Long?
)
