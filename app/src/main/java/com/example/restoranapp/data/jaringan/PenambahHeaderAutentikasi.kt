package com.example.restoranapp.data.jaringan

import okhttp3.Interceptor
import okhttp3.Response

/** Menambahkan header Basic Auth ke setiap request ke server restoran. */
class PenambahHeaderAutentikasi : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestAsli = chain.request()
        val headerAutentikasi = PenyimpanAkun.buatHeaderAutentikasi()
            ?: return chain.proceed(requestAsli)

        val requestDenganAutentikasi = requestAsli.newBuilder()
            .header("Authorization", headerAutentikasi)
            .build()
        return chain.proceed(requestDenganAutentikasi)
    }
}
