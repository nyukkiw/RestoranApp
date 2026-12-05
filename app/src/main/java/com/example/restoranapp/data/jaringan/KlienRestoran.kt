package com.example.restoranapp.data.jaringan

import com.example.restoranapp.BuildConfig
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Satu-satunya tempat yang merakit Retrofit. Alamat dasar diambil dari BuildConfig.BASE_URL. */
object KlienRestoran {

    private const val BATAS_WAKTU_DETIK = 20L

    private val klienHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(PenambahHeaderAutentikasi())
            .connectTimeout(BATAS_WAKTU_DETIK, TimeUnit.SECONDS)
            .readTimeout(BATAS_WAKTU_DETIK, TimeUnit.SECONDS)
            .build()
    }

    val layananRestoran: LayananRestoran by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(klienHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LayananRestoran::class.java)
    }
}
