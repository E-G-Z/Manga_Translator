package com.mreapps.manga_translator.network

import com.mreapps.manga_translator.network.interceptors.authInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private var api: MangaApi? = null

    fun create (tokenProvider: () -> String? = {null}): MangaApi{
        return api?: synchronized(this){
            api?:buildApi(tokenProvider).also { api = it }
        }
    }
    private fun buildApi (tokenProvider: () -> String?): MangaApi{
        val client = OkHttpClient.Builder()
            .addInterceptor (authInterceptor(tokenProvider))
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MangaApi::class.java)

    }
}