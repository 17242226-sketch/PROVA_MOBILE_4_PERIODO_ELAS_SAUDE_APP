package com.example.elasaude.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.elasaude.data.Repository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ProfessionalsViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = Repository(application.applicationContext)

    // Lista vinda do banco de dados (Flow interno)
    private val _allProfessionals = repo.professionalsFlow()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Estado do texto de busca
    private val _searchQuery = MutableStateFlow("")

    // Lista pública FILTRADA (Combina a lista do banco com o texto da busca)
    val filteredProfessionals = combine(_allProfessionals, _searchQuery) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter {
                it.nome.contains(query, ignoreCase = true) ||
                        it.especialidade.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Função chamada pela tela para atualizar a busca
    fun search(query: String) {
        _searchQuery.value = query
    }
}