package com.example.protocolosinduztekapp.data.model

import com.example.protocolosinduztekapp.repository.models.PruebaEntity


data class PruebaDto(
    val id: Long,
    val equipoId: Long,
    val codigoEquipo: String,
    val tipoEquipo: String,
    val valorMedicion: String,
    val fecha: String,
    val fotoUri: String?,
    val latitud: Double?,
    val longitud: Double?
)


data class PruebaRequest(
    val equipoId: Long,
    val valorMedicion: String,
    val fotoUri: String?,
    val latitud: Double?,
    val longitud: Double?
)

fun PruebaDto.toEntity() = PruebaEntity(
    id = id,
    equipoId = equipoId,
    codigoEquipo = codigoEquipo,
    tipoEquipo = tipoEquipo,
    valorMedicion = valorMedicion,
    fecha = fecha,
    fotoUri = fotoUri,
    latitud = latitud,
    longitud = longitud
)