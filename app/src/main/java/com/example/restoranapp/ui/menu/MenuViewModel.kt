package com.example.restoranapp.ui.menu

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoranapp.data.repositori.HasilApi
import com.example.restoranapp.data.repositori.RepositoriMenu
import kotlinx.coroutines.launch

class MenuViewModel(
    private val repositoriMenu: RepositoriMenu = RepositoriMenu()
) : ViewModel() {

    private val _keadaan = MutableLiveData(KeadaanMenu())
    val keadaan: LiveData<KeadaanMenu> = _keadaan

    init {
        muatMenu()
    }

    fun muatMenu() {
        val keadaanSaatIni = _keadaan.value ?: KeadaanMenu()
        if (keadaanSaatIni.sedangMemuat) return

        _keadaan.value = keadaanSaatIni.copy(sedangMemuat = true, pesanKesalahan = null)

        viewModelScope.launch {
            when (val hasil = repositoriMenu.ambilDaftarMenu()) {
                is HasilApi.Berhasil -> _keadaan.value = KeadaanMenu(
                    sudahPernahDimuat = true,
                    daftarMakanan = hasil.data
                )
                is HasilApi.Gagal -> _keadaan.value = keadaanSaatIni.copy(
                    sedangMemuat = false,
                    pesanKesalahan = hasil.pesan
                )
            }
        }
    }
}
