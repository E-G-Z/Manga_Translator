package com.mreapps.manga_translator.network.models

data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val accessToken: String, val refreshToken: String, val user: User)
data class User(val id:Int, val email: String, val name: String)

data class RegisterRequest(val name: String, val email: String, val password: String)

data class RefreshRequest(val refreshToken: String )

data class RefreshResponse(val accessToken: String)

data class OcrResponse(val texto: String)