package com.mreapps.manga_translator.auth

import com.mreapps.manga_translator.data.TokenManager
import com.mreapps.manga_translator.network.MangaApi
import com.mreapps.manga_translator.network.models.LoginRequest
import okio.IOException

class AuthRepo(
    private val api: MangaApi,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<Unit>{
        return try{
            val response = api.login(LoginRequest(email, password))
            val body = response.body()

            if(response.isSuccessful && body != null){
                tokenManager.saveToken(body.accessToken, body.refreshToken)
                Result.success(Unit)
            }else{
                Result.failure(Exception("Error Login"))
            }
        } catch (e: IOException){
            Result.failure(e)
        }
    }
}