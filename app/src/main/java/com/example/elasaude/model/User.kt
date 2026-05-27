package com.example.elasaude.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Long = 0L,
    val nome: String = "",
    val email: String = "",
    val cpf: String? = null,
    val telefone: String? = null,
    val nascimento: String? = null,
    val senha: String = ""
)
