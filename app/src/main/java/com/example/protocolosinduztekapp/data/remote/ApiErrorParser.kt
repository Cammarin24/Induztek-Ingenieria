package com.example.protocolosinduztekapp.data.remote

import com.example.protocolosinduztekapp.data.model.ApiError
import com.google.gson.Gson
import retrofit2.Response


fun Response<*>.mensajeError(): String {
    val texto = errorBody()?.string()
    val error = try {
        Gson().fromJson(texto, ApiError::class.java)
    } catch (e: Exception) {
        null
    }

    val primerErrorDeCampo = error?.errors?.values?.firstOrNull()
    return primerErrorDeCampo ?: error?.message ?: "Error del servidor (${code()})"
}


const val MENSAJE_SIN_CONEXION =
    "No se pudo conectar con el servidor. Revisa tu conexión o que el backend esté encendido."