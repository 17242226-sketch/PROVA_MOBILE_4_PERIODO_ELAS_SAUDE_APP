package com.example.elasaude.model

import kotlinx.serialization.Serializable

@Serializable
data class Professional(
    val id: Int,
    val nome: String,
    val crm: String,
    val especialidade: String,
    val foto: String? = null
)
