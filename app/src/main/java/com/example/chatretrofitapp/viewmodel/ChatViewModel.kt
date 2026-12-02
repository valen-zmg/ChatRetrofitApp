package com.example.chatretrofitapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatretrofitapp.data.*
import com.example.chatretrofitapp.network.RetrofitClient
import kotlinx.coroutines.launch

class   ChatViewModel : ViewModel() {
    private val api = RetrofitClient.api

    var currentUser by mutableStateOf<PersonaDTO?>(null)
        private set
    var personas by mutableStateOf<List<PersonaDTO>>(emptyList())
        private set
    var mensajes by mutableStateOf<List<MensajeDTO>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var sending by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun clearError() { error = null }

    fun login(nombre: String, onSuccess: () -> Unit) {
        val name = nombre.trim().lowercase()
        if (name.isBlank()) {
            error = "Escribe un nombre de usuario"
            return
        }
        viewModelScope.launch {
            loading = true
            error = null
            try {
                val existente = api.getPersonas()
                    .firstOrNull {
                        it.nombre.trim().lowercase() == name
                    }
                currentUser = existente ?: api.createPersona(PersonaRequest(name))
                onSuccess()
            } catch (e: Exception) {
                error = "No se pudo ingresar: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    fun loadMensajes() {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                personas = api.getPersonas()
                mensajes = api.getMensajes().sortedBy { it.id }
            } catch (e: Exception) {
                error = "Error al cargar mensajes: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    fun sendMensaje(texto: String) {
        val user = currentUser ?: return
        if (texto.isBlank()) return
        viewModelScope.launch {
            sending = true
            error = null
            try {
                api.sendMensaje(MensajeRequest(persona_id = user.id, mensaje = texto.trim()))
                personas = api.getPersonas()
                mensajes = api.getMensajes().sortedBy { it.id }
            } catch (e: Exception) {
                error = "Error al enviar: ${e.message}"
            } finally {
                sending = false
            }
        }
    }

    fun nombreDe(mensaje: MensajeDTO): String =
        mensaje.persona?.nombre
            ?: personas.firstOrNull {
                it.id == mensaje.persona_id
            }?.nombre
            ?: "Desconocido"

    fun esMio(mensaje: MensajeDTO): Boolean = mensaje.persona_id == currentUser?.id

    fun logout() {
        currentUser = null
        mensajes = emptyList()
    }
}