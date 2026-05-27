package com.example.elasaude.model

import kotlinx.serialization.Serializable

@Serializable
data class Appointment(
    val id: Long,
    val usuarioId: Long,
    val profissionalId: Int,
    val dataHora: String,
    val status: String = "pendente"
)
