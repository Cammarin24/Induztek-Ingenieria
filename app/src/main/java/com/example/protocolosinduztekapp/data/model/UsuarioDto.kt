package com.example.protocolosinduztekapp.data.model

import com.example.protocolosinduztekapp.repository.models.UserEntity


data class LoginRequest(
    val username: String,
    val password: String
)


data class UsuarioDto(
    val id: Int,
    val username: String,
    val role: String
)

fun UsuarioDto.toEntity() = UserEntity(
    id = id,
    username = username,
    password = "",
    role = role
)