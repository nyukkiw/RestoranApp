package com.example.restoranapp.ui.statistik

import android.app.DatePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.restoranapp.R
import com.example.restoranapp.databinding.FragmentLayarStatistikBinding
import com.example.restoranapp.util.PengolahWaktuWib
import com.example.restoranapp.util.formatRupiah
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.IOException

/**
 * Menampilkan statistik penjualan berbasis zona waktu WIB (mengambil semua halaman
 * daftar pesanan dan melengkapi total/item dari detail pesanan) serta fitur laporan
 * (pratinjau teks, bagikan, salin, dan ekspor CSV).
 */
class   LayarStatistikFragment : Fragment(R.layout.fragment_layar_statistik) {

    private val viewModel: StatistikViewModel by viewModels()
    private val adapterRekapMenu = AdapterRekapMenu()
    private val adapterRekapHarian = AdapterRekapHarian()

    private var tampilanTerikat: FragmentLayarStatistikBinding? = null
    private val tampilan get() = checkNotNull(tampilanTerikat)

    private var sedangSinkronChip = false

    private val peluncurSimpanCsv = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uriTujuan ->
        if (uriTujuan != null) {
            simpanLaporanCsvKeUri(uriTujuan)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tampilanTerikat = FragmentLayarStatistikBinding.bind(view)

        tampilan.daftarRekapMenu.layoutManager = LinearLayoutManager(requireContext())
        tampilan.daftarRekapMenu.adapter = adapterRekapMenu

        tampilan.daftarRekapHarian.layoutManager = LinearLayoutManager(requireContext())
        tampilan.daftarRekapHarian.adapter = adapterRekapHarian

        tampilan.tombolMuatUlang.setOnClickListener { viewModel.muatUlang() }
        tampilan.tombolCobaLagi.setOnClickListener { viewModel.muatUlang() }
        tampilan.tombolLihatLaporan.setOnClickListener { tampilkanPratinjauLaporan() }
        tampilan.tombolBagikanLaporan.setOnClickListener { bagikanLaporanTeks() }
        tampilan.tombolSalinLaporan.setOnClickListener { salinLaporanTeks() }
        tampilan.tombolEksporCsv.setOnClickListener { mulaiEksporCsv() }

        siapkanPilihanPeriode()
        viewModel.keadaan.observe(viewLifecycleOwner, ::tampilkanKeadaan)
    }

    override fun onDestroyView() {
        tampilanTerikat = null
        super.onDestroyView()
    }

    /** Menghubungkan chip periode WIB (Hari ini, Kemarin, 7 hari, Pilih tanggal) dengan StatistikViewModel. */
    private fun siapkanPilihanPeriode() {
        tampilan.chipHariIni.setOnClickListener {
            if (!sedangSinkronChip) viewModel.pilihHariIni()
        }
        tampilan.chipKemarin.setOnClickListener {
            if (!sedangSinkronChip) viewModel.pilihKemarin()
        }
        tampilan.chipTujuhHari.setOnClickListener {
            if (!sedangSinkronChip) viewModel.pilihTujuhHari()
        }
        tampilan.chipPilihTanggal.setOnClickListener {
            if (!sedangSinkronChip) bukaPemilihTanggalWib()
        }
    }

    /** Membuka dialog kalender agar pengguna memilih satu tanggal khusus dalam zona waktu WIB. */
    private fun bukaPemilihTanggalWib() {
        val tanggalSaatIni = viewModel.keadaan.value?.tanggalAwalWib
            ?: PengolahWaktuWib.tanggalHariIniWib()
        val (tahun, bulan, hari) = PengolahWaktuWib.uraiKomponenTanggal(tanggalSaatIni)
            ?: Triple(2026, 1, 1)

        val dialog = DatePickerDialog(
            requireContext(),
            { _, tahunDipilih, bulanIndeks0, hariDipilih ->
                val tanggalWib = PengolahWaktuWib.buatTanggalWib(
                    tahunDipilih,
                    bulanIndeks0 + 1,
                    hariDipilih
                )
                viewModel.pilihTanggalWib(tanggalWib)
            },
            tahun,
            bulan - 1,
            hari
        )
        dialog.setOnCancelListener {
            viewModel.keadaan.value?.let { sinkronkanChipPeriode(it.pilihanPeriode) }
        }
        dialog.show()
    }

    private fun tampilkanKeadaan(keadaan: KeadaanStatistik) {
        sinkronkanChipPeriode(keadaan.pilihanPeriode)

        val labelPeriode = PembuatLaporan.buatLabelPeriode(
            keadaan.tanggalAwalWib,
            keadaan.tanggalAkhirWib
        )
        tampilan.teksPeriodeAktif.text = getString(R.string.label_periode_aktif, labelPeriode)
        tampilan.tombolMuatUlang.isEnabled = !keadaan.sedangMemuat

        val ringkasan = keadaan.ringkasan
        val adaPesanan = ringkasan != null && ringkasan.totalPesanan > 0
        val kosong = !keadaan.sedangMemuat &&
            keadaan.sudahPernahDimuat &&
            ringkasan != null &&
            ringkasan.totalPesanan == 0

        tampilan.kontainerPemuatan.visibility = tampilkanJika(keadaan.sedangMemuat)
        tampilan.teksStatusPemuatan.text = if (keadaan.progresDetailTotal > 0) {
            getString(
                R.string.status_memuat_detail_statistik,
                keadaan.progresDetailSelesai,
                keadaan.progresDetailTotal
            )
        } else {
            getString(R.string.status_memuat_daftar_statistik)
        }

        tampilan.gulirStatistik.visibility = tampilkanJika(!keadaan.sedangMemuat && adaPesanan)
        tampilan.teksStatistikKosong.visibility = tampilkanJika(kosong)
        tampilkanBilahKesalahan(keadaan.pesanKesalahan, adaPesanan)

        if (ringkasan != null && adaPesanan) {
            tampilkanRingkasan(ringkasan)
        }
    }

    private fun sinkronkanChipPeriode(pilihan: PilihanPeriode) {
        val idChip = when (pilihan) {
            PilihanPeriode.HARI_INI -> R.id.chip_hari_ini
            PilihanPeriode.KEMARIN -> R.id.chip_kemarin
            PilihanPeriode.TUJUH_HARI -> R.id.chip_tujuh_hari
            PilihanPeriode.TANGGAL_PILIHAN -> R.id.chip_pilih_tanggal
        }
        if (tampilan.grupPeriode.checkedChipId == idChip) return
        sedangSinkronChip = true
        tampilan.grupPeriode.check(idChip)
        sedangSinkronChip = false
    }

    /** Mengisi kartu pendapatan, total pesanan dan porsi, rincian status, rekap harian, serta menu terlaris. */
    private fun tampilkanRingkasan(ringkasan: RingkasanStatistik) {
        tampilan.teksPendapatanSelesai.text = formatRupiah(ringkasan.pendapatanSelesaiRupiah)
        tampilan.teksNilaiAktif.text = formatRupiah(ringkasan.nilaiPesananAktifRupiah)
        tampilan.teksTotalNonBatal.text = formatRupiah(ringkasan.totalOmzetNonBatalRupiah)
        tampilan.teksRataRataSelesai.text = formatRupiah(ringkasan.rataRataPesananSelesaiRupiah)

        tampilan.teksTotalPesanan.text = ringkasan.totalPesanan.toString()
        tampilan.teksTotalPorsi.text = ringkasan.totalPorsiTerjual.toString()
        tampilan.teksJumlahBaru.text = ringkasan.jumlahBaru.toString()
        tampilan.teksJumlahDiproses.text = ringkasan.jumlahDiproses.toString()
        tampilan.teksJumlahSelesai.text = ringkasan.jumlahSelesai.toString()
        tampilan.teksJumlahDibatalkan.text = ringkasan.jumlahDibatalkan.toString()

        val adaDetailGagal = ringkasan.jumlahDetailGagal > 0
        tampilan.teksPeringatanDetail.visibility = tampilkanJika(adaDetailGagal)
        if (adaDetailGagal) {
            tampilan.teksPeringatanDetail.text = getString(
                R.string.peringatan_detail_gagal,
                ringkasan.jumlahDetailGagal
            )
        }

        val tampilkanRekapHarian = ringkasan.rekapHarian.size > 1
        tampilan.kartuRekapHarian.visibility = tampilkanJika(tampilkanRekapHarian)
        if (tampilkanRekapHarian) {
            adapterRekapHarian.submitList(ringkasan.rekapHarian)
        }

        val adaRekapMenu = ringkasan.rekapMenu.isNotEmpty()
        adapterRekapMenu.submitList(ringkasan.rekapMenu)
        tampilan.daftarRekapMenu.visibility = tampilkanJika(adaRekapMenu)
        tampilan.teksRekapMenuKosong.visibility = tampilkanJika(!adaRekapMenu)
    }

    private fun tampilkanBilahKesalahan(pesanKesalahan: String?, adaDataLama: Boolean) {
        tampilan.bilahKesalahan.visibility = tampilkanJika(pesanKesalahan != null)
        if (pesanKesalahan == null) return

        tampilan.teksPesanKesalahan.text = if (adaDataLama) {
            getString(R.string.pesan_menampilkan_data_terakhir, pesanKesalahan)
        } else {
            pesanKesalahan
        }
    }

    /** Menampilkan dialog pratinjau laporan penjualan berbasis teks lengkap dengan tombol Salin dan Bagikan. */
    private fun tampilkanPratinjauLaporan() {
        val ringkasan = viewModel.keadaan.value?.ringkasan ?: return
        val teksLaporan = PembuatLaporan.buatLaporanTeks(ringkasan)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.judul_dialog_laporan)
            .setMessage(teksLaporan)
            .setPositiveButton(R.string.tombol_bagikan_laporan) { _, _ -> bagikanLaporanTeks() }
            .setNeutralButton(R.string.tombol_salin_laporan) { _, _ -> salinLaporanTeks() }
            .setNegativeButton(R.string.tombol_tutup, null)
            .show()
    }

    /** Membagikan teks laporan penjualan ke aplikasi lain menggunakan Intent.ACTION_SEND. */
    private fun bagikanLaporanTeks() {
        val ringkasan = viewModel.keadaan.value?.ringkasan ?: return
        val teksLaporan = PembuatLaporan.buatLaporanTeks(ringkasan)
        val subjek = "Laporan Penjualan ${
            PembuatLaporan.buatLabelPeriode(ringkasan.tanggalAwalWib, ringkasan.tanggalAkhirWib)
        }"

        val intentBagikan = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subjek)
            putExtra(Intent.EXTRA_TEXT, teksLaporan)
        }
        startActivity(Intent.createChooser(intentBagikan, getString(R.string.judul_bagikan_laporan)))
    }

    /** Menyalin teks laporan penjualan ke papan klip perangkat dan menampilkan notifikasi Toast. */
    private fun salinLaporanTeks() {
        val ringkasan = viewModel.keadaan.value?.ringkasan ?: return
        val teksLaporan = PembuatLaporan.buatLaporanTeks(ringkasan)
        val papanKlip = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        papanKlip.setPrimaryClip(ClipData.newPlainText("Laporan Penjualan", teksLaporan))
        Toast.makeText(requireContext(), R.string.pesan_laporan_disalin, Toast.LENGTH_SHORT).show()
    }

    /** Membuka pemilih lokasi penyimpanan sistem untuk mengekspor laporan penjualan sebagai berkas CSV. */
    private fun mulaiEksporCsv() {
        val ringkasan = viewModel.keadaan.value?.ringkasan ?: return
        val namaFile = PembuatLaporan.buatNamaFileCsv(
            ringkasan.tanggalAwalWib,
            ringkasan.tanggalAkhirWib
        )
        peluncurSimpanCsv.launch(namaFile)
    }

    private fun simpanLaporanCsvKeUri(uriTujuan: Uri) {
        val ringkasan = viewModel.keadaan.value?.ringkasan ?: return
        val isiCsv = PembuatLaporan.buatLaporanCsv(ringkasan)
        try {
            requireContext().contentResolver.openOutputStream(uriTujuan)?.use { aliran ->
                aliran.write(isiCsv.toByteArray(Charsets.UTF_8))
                aliran.flush()
            } ?: throw IOException("Tidak dapat membuka berkas tujuan.")
            Toast.makeText(requireContext(), R.string.pesan_csv_tersimpan, Toast.LENGTH_SHORT).show()
        } catch (kesalahan: IOException) {
            Toast.makeText(
                requireContext(),
                getString(R.string.pesan_csv_gagal, kesalahan.localizedMessage ?: "kesalahan I/O"),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun tampilkanJika(kondisi: Boolean): Int = if (kondisi) View.VISIBLE else View.GONE
}
