package com.mreapps.manga_translator.network

import com.mreapps.manga_translator.network.models.LoginRequest
import com.mreapps.manga_translator.network.models.LoginResponse
import com.mreapps.manga_translator.network.models.OcrResponse
import com.mreapps.manga_translator.network.models.RefreshRequest
import com.mreapps.manga_translator.network.models.RefreshResponse
import com.mreapps.manga_translator.network.models.RegisterRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part


interface MangaApi {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>
    @POST("refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<RefreshResponse>
    @Multipart
    @POST("ocr")
    suspend fun getOcr(@Part file: MultipartBody.Part): OcrResponse
}