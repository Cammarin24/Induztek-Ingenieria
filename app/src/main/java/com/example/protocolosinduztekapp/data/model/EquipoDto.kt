package com.example.protocolosinduztekapp.data.model

import com.example.protocolosinduztekapp.repository.models.EquipoEntity


data class EquipoDto(
    val id: Long,
    val codigo: String,
    val tipo: String,
    val marca: String,
    val instalacion: String,
    val fotoPlacaUri: String?
)


data class EquipoRequest(
    val codigo: String,
    val tipo: String,
    val marca: String,
    val instalacion: String,
    val fotoPlacaUri: String?
)


fun EquipoDto.toEntity() = EquipoEntity(
    id = id,
    codigo = codigo,
    tipo = tipo,
    marca = marca,
    instalacion = instalacion,
    fotoPlacaUri = fotoPlacaUri
)