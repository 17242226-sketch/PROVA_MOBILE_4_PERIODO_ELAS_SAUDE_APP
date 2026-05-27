package com.example.elasaude.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.elasaude.data.Repository
import com.example.elasaude.model.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = Repository(application.applicationContext)

    val users = repo.usersFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val loggedUser = repo.loggedUserFlow()
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    init {
        viewModelScope.launch {
            repo.ensureInitialProfessionals()
        }
    }

    fun registerUser(
        nome: String,
        email: String,
        cpf: String?,
        telefone: String?,
        nascimento: String?,
        senha: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val exist = users.value.any { it.email.equals(email, ignoreCase = true) }

            if (exist) {
                onResult(false, "Este e-mail já está cadastrado.")
            } else {
                val novo = User(
                    id = System.currentTimeMillis(),
                    nome = nome,
                    email = email,
                    cpf = cpf,
                    telefone = telefone,
                    nascimento = nascimento,
                    senha = senha
                )
                repo.addUser(novo)
                onResult(true, "Cadastro realizado")
            }
        }
    }

    fun login(email: String, senha: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val user = users.value.find {
                it.email.equals(email, ignoreCase = true) && it.senha == senha
            }

            if (user == null) {
                onResult(false, "E-mail ou senha inválidos.")
            } else {
                repo.saveLoggedUser(user)
                onResult(true, "Login OK")
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            repo.saveLoggedUser(null)
            onComplete()
        }
    }
}