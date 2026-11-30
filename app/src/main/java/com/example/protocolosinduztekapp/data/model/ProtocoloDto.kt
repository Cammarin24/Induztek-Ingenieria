package com.example.protocolosinduztekapp.data.model


data class ProtocoloDto(
    val numero: String,
    val resultado: String,
    val prueba: PruebaDto,
    val equipo: EquipoDto?,
    val anterior: PruebaDto?,
    val variacionPorcentaje: Double?,
    val requiereRevision: Boolean
)