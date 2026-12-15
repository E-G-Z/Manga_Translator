package com.mreapps.manga_translator.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class AuthViewModel(private val repo: AuthRepo): ViewModel() {
    fun login(email: String, password: String){
        viewModelScope.launch {
            repo.login(email, password)
                .onSuccess {  }
                .onFailure {  }
        }
    }
}