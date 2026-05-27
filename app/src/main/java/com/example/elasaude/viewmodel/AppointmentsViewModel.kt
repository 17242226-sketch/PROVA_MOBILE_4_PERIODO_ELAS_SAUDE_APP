package com.example.elasaude.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.elasaude.data.Repository
import com.example.elasaude.model.Appointment
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppointmentsViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = Repository(application.applicationContext)

    val appointments = repo.appointmentsFlow().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun createAppointment(usuarioId: Long, profissionalId: Int, dataHora: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val ap = Appointment(id = System.currentTimeMillis(), usuarioId = usuarioId, profissionalId = profissionalId, dataHora = dataHora)
            repo.addAppointment(ap)
            onResult(true, "Agendamento realizado")
        }
    }

    fun cancelAppointment(id: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            repo.removeAppointmentById(id)
            onResult(true)
        }
    }
}
