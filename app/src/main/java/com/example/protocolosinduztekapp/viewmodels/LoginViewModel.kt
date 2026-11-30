package com.example.protocolosinduztekapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.protocolosinduztekapp.data.model.toEntity
import com.example.protocolosinduztekapp.repository.InduztekRepository
import com.example.protocolosinduztekapp.repository.models.UserEntity
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: InduztekRepository) : ViewModel() {


    var username by mutableStateOf("")
    var password by mutableStateOf("")


    var errorMessage by mutableStateOf<String?>(null)
        private set

    var loggedInUser by mutableStateOf<UserEntity?>(null)
        private set


    var cargando by mutableStateOf(false)
        private set


    fun login(onSuccess: (UserEntity) -> Unit) {
        if (cargando) return
        viewModelScope.launch {
            if (username.isBlank() || password.isBlank()) {
                errorMessage = "Por favor completa todos los campos"
                return@launch
            }

            cargando = true
            repository.login(username, password)
                .onSuccess { usuario ->
                    val user = usuario.toEntity()
                    errorMessage = null
                    loggedInUser = user
                    onSuccess(user)
                }
                .onFailure { error ->
                    errorMessage = error.message
                }
            cargando = false
        }
    }
}