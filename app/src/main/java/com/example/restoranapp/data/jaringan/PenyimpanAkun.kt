package com.example.restoranapp.data.jaringan

import okhttp3.Credentials

/**
 * Menyimpan akun pelayan HANYA di memori selama aplikasi berjalan.
 * Sengaja tidak ditulis ke disk, repositori, log, atau kode sumber.
 */
object PenyimpanAkun {
    private var namaPengguna: String? = null
    private var kataSandi: String? = null

    fun simpan(namaPengguna: String, kataSandi: String) {
        this.namaPengguna = namaPengguna
        this.kataSandi = kataSandi
    }

    fun hapus() {
        namaPengguna = null
        kataSandi = null
    }

    fun sudahMasuk(): Boolean = namaPengguna != null && kataSandi != null

    /** Nilai header Authorization berformat Basic Auth, atau null jika belum masuk. */
    fun buatHeaderAutentikasi(): String? {
        val nama = namaPengguna ?: return null
        val sandi = kataSandi ?: return null
        return Credentials.basic(nama, sandi)
    }
}
