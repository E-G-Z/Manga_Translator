package com.mreapps.manga_translator.application

import android.app.Application
import com.mreapps.manga_translator.auth.AuthRepo
import com.mreapps.manga_translator.data.TokenManager
import com.mreapps.manga_translator.network.RetrofitClient

class TranslatorApp : Application() {
    val tokenManager by lazy { TokenManager(this) }
    val api by lazy {
        RetrofitClient.create {
            tokenManager.getAccessToken()
        }
    }
    val authRepo by lazy { AuthRepo(api, tokenManager) }
}