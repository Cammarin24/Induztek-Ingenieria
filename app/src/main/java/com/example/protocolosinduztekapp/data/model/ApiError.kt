package com.example.protocolosinduztekapp.data.model

data class ApiError(
    val status: Int?,
    val message: String?,
    val errors: Map<String, String>?
)