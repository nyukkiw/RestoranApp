package com.example.restoranapp.ui.masuk

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.restoranapp.BuildConfig
import com.example.restoranapp.data.jaringan.PenyimpanAkun
import com.example.restoranapp.databinding.ActivityMasukBinding
import com.example.restoranapp.ui.utama.UtamaActivity

class MasukActivity : AppCompatActivity() {

    private lateinit var tampilan: ActivityMasukBinding
    private val viewModel: MasukViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        tampilan = ActivityMasukBinding.inflate(layoutInflater)
        setContentView(tampilan.root)
        terapkanJarakBilahSistem()

        tampilan.tombolMasuk.setOnClickListener { kirimIsianMasuk() }
        viewModel.keadaan.observe(this, ::tampilkanKeadaan)
        siapkanTombolLewatiMasukDebug()
    }

    // HAPUS fungsi ini, tombolnya di activity_masuk.xml, dan string-nya sebelum pengumpulan tugas.
    // Tombol hanya tampil di build debug dan memakai akun palsu, jadi permintaan yang
    // butuh login asli tetap ditolak server.
    private fun siapkanTombolLewatiMasukDebug() {
        if (!BuildConfig.DEBUG) return

        tampilan.tombolLewatiMasukDebug.visibility = View.VISIBLE
        tampilan.tombolLewatiMasukDebug.setOnClickListener {
            PenyimpanAkun.simpan(AKUN_PALSU_DEBUG, AKUN_PALSU_DEBUG)
            pindahKeHalamanUtama()
        }
    }

    private fun kirimIsianMasuk() {
        val namaPengguna = tampilan.isianNamaPengguna.text?.toString().orEmpty()
        val kataSandi = tampilan.isianKataSandi.text?.toString().orEmpty()
        viewModel.masuk(namaPengguna, kataSandi)
    }

    private fun tampilkanKeadaan(keadaan: KeadaanMasuk) {
        val sedangMemuat = keadaan is KeadaanMasuk.Memuat
        tampilan.indikatorPemuatan.visibility = if (sedangMemuat) View.VISIBLE else View.GONE
        tampilan.tombolMasuk.isEnabled = !sedangMemuat

        when (keadaan) {
            is KeadaanMasuk.Gagal -> tampilkanPesanKesalahan(keadaan.pesan)
            is KeadaanMasuk.Berhasil -> pindahKeHalamanUtama()
            KeadaanMasuk.Diam, KeadaanMasuk.Memuat -> tampilan.teksPesanKesalahan.visibility = View.GONE
        }
    }

    private fun tampilkanPesanKesalahan(pesan: String) {
        tampilan.teksPesanKesalahan.text = pesan
        tampilan.teksPesanKesalahan.visibility = View.VISIBLE
    }

    private fun pindahKeHalamanUtama() {
        startActivity(Intent(this, UtamaActivity::class.java))
        finish()
    }

    private companion object {
        const val AKUN_PALSU_DEBUG = "debug"
    }

    private fun terapkanJarakBilahSistem() {
        ViewCompat.setOnApplyWindowInsetsListener(tampilan.akarMasuk) { tampilanAkar, insets ->
            val bilahSistem = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            tampilanAkar.setPadding(bilahSistem.left, bilahSistem.top, bilahSistem.right, bilahSistem.bottom)
            insets
        }
    }
}
