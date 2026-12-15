package com.mreapps.manga_translator.network.interceptors

import okhttp3.Interceptor

fun authInterceptor(tokenProvider: () -> String?): Interceptor{
    return Interceptor{ ch ->

        val original = ch.request()

        val path = original.url.encodedPath

        val isPublic = path.endsWith("/login") || path.endsWith("/register")

        val token = if (isPublic) null else tokenProvider()

        val request = ch.request().newBuilder().apply {
            if (token != null) addHeader("Authorization", "Bearer $token")
        }.build()
        ch.proceed(request)
    }
}