package com.example.protocolosinduztekapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.protocolosinduztekapp.repository.data.UserDao
import com.example.protocolosinduztekapp.repository.models.UserEntity
import kotlinx.coroutines.launch

class LoginViewModel(private val userDao: UserDao) : ViewModel() {

    // Estados para los campos de texto
    var username by mutableStateOf("")
    var password by mutableStateOf("")

    // Estados para controlar mensajes de error o éxito
    var errorMessage by mutableStateOf<String?>(null)
        private set

    var loggedInUser by mutableStateOf<UserEntity?>(null)
        private set

    // Función que se ejecuta al presionar "Ingresar"
    fun login(onSuccess: (UserEntity) -> Unit) {
        viewModelScope.launch {
            if (username.isBlank() || password.isBlank()) {
                errorMessage = "Por favor completa todos los campos"
                return@launch
            }

            val user = userDao.login(username, password)
            if (user != null) {
                errorMessage = null
                loggedInUser = user
                onSuccess(user) // ¡Login exitoso! Devolvemos el usuario (con su rol)
            } else {
                errorMessage = "Usuario o contraseña incorrectos"
            }
        }
    }
}