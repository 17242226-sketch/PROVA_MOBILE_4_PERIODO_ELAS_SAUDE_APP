package com.example.elasaude.data

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.elasaude.model.Appointment
import com.example.elasaude.model.Professional
import com.example.elasaude.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// Cria o DataStore
private val Context.dataStore by preferencesDataStore(name = "elas_saude_prefs")

// Chaves
object DataStoreKeys {
    val USERS = stringPreferencesKey("usuarios_json")
    val LOGGED_USER = stringPreferencesKey("usuario_logado_json")
    val PROFESSIONALS = stringPreferencesKey("profissionais_json")
    val APPOINTMENTS = stringPreferencesKey("agendamentos_json")
}

class DataStoreManager(private val context: Context) {

    private val json = Json {
        encodeDefaults = true
        prettyPrint = false
        ignoreUnknownKeys = true
        isLenient = true
    }

    // ----------------------------
    // USERS
    // ----------------------------
    suspend fun saveUsers(list: List<User>) {
        context.dataStore.edit { prefs ->
            val stringJson = json.encodeToString(list)
            prefs[DataStoreKeys.USERS] = stringJson
            Log.d("DataStore", "Usuários salvos: $stringJson") // Log para debug
        }
    }

    fun usersFlow(): Flow<List<User>> =
        context.dataStore.data.map { prefs ->
            val jsonString = prefs[DataStoreKeys.USERS]
            if (!jsonString.isNullOrBlank()) {
                try {
                    json.decodeFromString<List<User>>(jsonString)
                } catch (e: Exception) {
                    Log.e("DataStore", "Erro ao ler usuários: ${e.message}")
                    emptyList()
                }
            } else {
                emptyList()
            }
        }

    // ----------------------------
    // LOGGED USER
    // ----------------------------
    suspend fun saveLoggedUser(user: User?) {
        context.dataStore.edit { prefs ->
            if (user == null) {
                prefs.remove(DataStoreKeys.LOGGED_USER)
            } else {
                prefs[DataStoreKeys.LOGGED_USER] = json.encodeToString(user)
            }
        }
    }

    fun loggedUserFlow(): Flow<User?> =
        context.dataStore.data.map { prefs ->
            val jsonString = prefs[DataStoreKeys.LOGGED_USER]
            if (!jsonString.isNullOrBlank()) {
                try {
                    json.decodeFromString<User>(jsonString)
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
        }

    // ----------------------------
    // PROFESSIONALS
    // ----------------------------
    suspend fun saveProfessionals(list: List<Professional>) {
        context.dataStore.edit { prefs ->
            prefs[DataStoreKeys.PROFESSIONALS] = json.encodeToString(list)
        }
    }

    fun professionalsFlow(): Flow<List<Professional>> =
        context.dataStore.data.map { prefs ->
            val str = prefs[DataStoreKeys.PROFESSIONALS]
            if (!str.isNullOrBlank()) {
                try { json.decodeFromString(str) } catch(e: Exception) { emptyList() }
            } else emptyList()
        }

    // ----------------------------
    // APPOINTMENTS
    // ----------------------------
    suspend fun saveAppointments(list: List<Appointment>) {
        context.dataStore.edit { prefs ->
            prefs[DataStoreKeys.APPOINTMENTS] = json.encodeToString(list)
        }
    }

    fun appointmentsFlow(): Flow<List<Appointment>> =
        context.dataStore.data.map { prefs ->
            val str = prefs[DataStoreKeys.APPOINTMENTS]
            if (!str.isNullOrBlank()) {
                try { json.decodeFromString(str) } catch(e: Exception) { emptyList() }
            } else emptyList()
        }
}