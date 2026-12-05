package com.example.restoranapp.ui.utama

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.restoranapp.R
import com.example.restoranapp.data.jaringan.PenyimpanAkun
import com.example.restoranapp.databinding.ActivityUtamaBinding
import com.example.restoranapp.ui.masuk.MasukActivity
import com.example.restoranapp.ui.menu.LayarMenuFragment
import com.example.restoranapp.ui.pesananbaru.LayarPesananBaruFragment
import com.example.restoranapp.ui.riwayat.LayarRiwayatFragment
import com.example.restoranapp.ui.statistik.LayarStatistikFragment

/** Halaman utama: wadah untuk empat layar yang dipilih lewat navigasi bawah. */
class UtamaActivity : AppCompatActivity() {

    private lateinit var tampilan: ActivityUtamaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Akun hanya ada di memori, jadi jika proses aplikasi dimatikan sistem, minta masuk lagi.
        if (!PenyimpanAkun.sudahMasuk()) {
            kembaliKeLayarMasuk()
            return
        }

        enableEdgeToEdge()
        tampilan = ActivityUtamaBinding.inflate(layoutInflater)
        setContentView(tampilan.root)
        terapkanJarakBilahSistem()
        siapkanNavigasiBawah(savedInstanceState)
    }

    private fun siapkanNavigasiBawah(savedInstanceState: Bundle?) {
        tampilan.navigasiBawah.setOnItemSelectedListener { itemTerpilih ->
            tampilkanLayar(buatLayarUntukTujuan(itemTerpilih.itemId))
            true
        }
        if (savedInstanceState == null) {
            tampilan.navigasiBawah.selectedItemId = R.id.tujuan_menu
        }
    }

    private fun buatLayarUntukTujuan(idTujuan: Int): Fragment = when (idTujuan) {
        R.id.tujuan_menu -> LayarMenuFragment()
        R.id.tujuan_pesanan_baru -> LayarPesananBaruFragment()
        R.id.tujuan_riwayat -> LayarRiwayatFragment()
        R.id.tujuan_statistik -> LayarStatistikFragment()
        else -> error("Tujuan navigasi tidak dikenal: $idTujuan")
    }

    private fun tampilkanLayar(layar: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.wadah_layar, layar)
            .commit()
    }

    private fun kembaliKeLayarMasuk() {
        startActivity(Intent(this, MasukActivity::class.java))
        finish()
    }

    private fun terapkanJarakBilahSistem() {
        ViewCompat.setOnApplyWindowInsetsListener(tampilan.akarUtama) { tampilanAkar, insets ->
            val bilahSistem = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            tampilanAkar.setPadding(bilahSistem.left, bilahSistem.top, bilahSistem.right, bilahSistem.bottom)
            insets
        }
    }
}
