package com.example.elasaude.data

import android.content.Context
import com.example.elasaude.model.Appointment
import com.example.elasaude.model.Professional
import com.example.elasaude.model.User
import kotlinx.coroutines.flow.first

class Repository(context: Context) {

    private val ds = DataStoreManager(context)

    private val defaultProfessionals = listOf(
        Professional(1, "Dra. Maria Silva", "12345/PE", "Ginecologia", null),
        Professional(2, "Dra. Ana Pereira", "98765/PE", "Obstetrícia", null),
        Professional(3, "Dra. Carla Mendes", "14725/PE", "Endocrinologia", null),
        Professional(4, "Dra. Maria Souza", "96385/PE", "Dermatologia", null)
    )

    suspend fun ensureInitialProfessionals() {
        val current = ds.professionalsFlow().first()
        if (current.isEmpty()) {
            ds.saveProfessionals(defaultProfessionals)
        }
    }

    // Usuários
    fun usersFlow() = ds.usersFlow()
    suspend fun saveUsers(list: List<User>) = ds.saveUsers(list)

    // Usuário logado
    fun loggedUserFlow() = ds.loggedUserFlow()
    suspend fun saveLoggedUser(user: User?) = ds.saveLoggedUser(user)

    // Profissionais
    fun professionalsFlow() = ds.professionalsFlow()

    // Agendamentos
    fun appointmentsFlow() = ds.appointmentsFlow()
    suspend fun saveAppointments(list: List<Appointment>) = ds.saveAppointments(list)

    // Helpers
    suspend fun addUser(user: User) {
        val list = usersFlow().first().toMutableList()
        list.add(user)
        saveUsers(list)
    }

    suspend fun addAppointment(appointment: Appointment) {
        val list = appointmentsFlow().first().toMutableList()
        list.add(appointment)
        saveAppointments(list)
    }

    suspend fun removeAppointmentById(id: Long) {
        val list = appointmentsFlow().first().toMutableList()
        list.removeIf { it.id == id }
        saveAppointments(list)
    }
}
